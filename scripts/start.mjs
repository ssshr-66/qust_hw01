import { spawn, spawnSync } from 'node:child_process';
import { existsSync } from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const frontend = path.join(root, 'frontend');
const windows = process.platform === 'win32';
const children = [];
const wait = ms => new Promise(resolve => setTimeout(resolve, ms));

function run(command, args, quiet = false, allowFailure = false) {
  const executable = windows && ['mvn', 'npm'].includes(command) ? command + '.cmd' : command;
  const result = spawnSync(executable, args, {
    cwd: root,
    stdio: quiet ? 'ignore' : 'inherit',
    shell: windows && executable.endsWith('.cmd')
  });
  if (result.error || result.status !== 0) {
    if (allowFailure) return false;
    throw result.error || new Error(command + ' 执行失败');
  }
  return true;
}

function start(command, args, cwd) {
  const child = spawn(command, args, { cwd, stdio: 'inherit' });
  child.on('error', error => console.error(command + ' 启动失败：', error.message));
  children.push(child);
  return child;
}

async function reachable(url) {
  try {
    const response = await fetch(url, { signal: AbortSignal.timeout(2000) });
    return response.ok;
  } catch {
    return false;
  }
}

async function waitFor(url, child, label, attempts = 60) {
  for (let i = 0; i < attempts; i++) {
    if (await reachable(url)) return;
    if (child.exitCode !== null) throw new Error(label + ' 启动失败，请检查端口和命令窗口日志');
    await wait(1000);
  }
  throw new Error(label + ' 启动超时，请检查端口和命令窗口日志');
}

function stopChildren() {
  for (const child of children) child.kill();
}
process.on('SIGINT', () => { stopChildren(); process.exit(0); });
process.on('SIGTERM', () => { stopChildren(); process.exit(0); });

async function waitForMySql() {
  for (let i = 0; i < 60; i++) {
    if (run('docker', ['compose', 'exec', '-T', 'mysql', 'mysqladmin', 'ping', '-h', '127.0.0.1', '-uroot', '-proot', '--silent'], true, true)) return;
    await wait(2000);
  }
  throw new Error('MySQL 启动超时，请检查 Docker Desktop');
}

async function main() {
  run('docker', ['compose', 'up', '-d']);

  console.log('等待 MySQL...');
  await waitForMySql();

  const backendUrl = 'http://127.0.0.1:8080/api/content/culture';
  if (await reachable(backendUrl)) {
    console.log('复用已运行的 Spring 后端');
  } else {
    run('mvn', ['-q', '-f', 'backend/pom.xml', 'package', '-DskipTests']);
    const backend = start('java', ['-jar', path.join(root, 'backend', 'target', 'folk-art-platform-0.1.0.jar')], root);
    console.log('等待 Spring 后端...');
    await waitFor(backendUrl, backend, 'Spring 后端');
  }

  const frontendUrl = 'http://127.0.0.1:5173/';
  if (await reachable(frontendUrl)) {
    console.log('复用已运行的 Vue 前端');
  } else {
    const vite = path.join(frontend, 'node_modules', 'vite', 'bin', 'vite.js');
    if (!existsSync(vite)) run('npm', ['--prefix', 'frontend', 'install']);
    const viteScript = path.join(frontend, 'node_modules', 'vite', 'bin', 'vite.js');
    const client = start(process.execPath, [viteScript, '--host', '127.0.0.1'], frontend);
    console.log('等待 Vue 前端...');
    await waitFor(frontendUrl, client, 'Vue 前端', 30);
  }

  console.log('项目已启动：http://localhost:5173');
  if (windows) {
    spawn('cmd.exe', ['/d', '/c', 'start "" http://localhost:5173'], { cwd: root, stdio: 'ignore', detached: true }).unref();
  } else {
    const opener = process.platform === 'darwin' ? 'open' : 'xdg-open';
    spawn(opener, ['http://localhost:5173'], { cwd: root, stdio: 'ignore', detached: true }).unref();
  }
  console.log('按 Ctrl+C 停止本次启动的前后端；MySQL 会继续运行。');
}

main().catch(error => {
  console.error(error.message);
  stopChildren();
  process.exitCode = 1;
});
