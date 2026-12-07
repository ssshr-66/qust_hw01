#!/usr/bin/env bash
set -e

ROOT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$ROOT_DIR"

BACKEND_PID=""
FRONTEND_PID=""

cleanup() {
  if [ -n "$FRONTEND_PID" ]; then
    kill "$FRONTEND_PID" 2>/dev/null || true
  fi
  if [ -n "$BACKEND_PID" ]; then
    kill "$BACKEND_PID" 2>/dev/null || true
  fi
}
trap cleanup EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

docker compose up -d

echo "等待 MySQL 启动..."
attempt=0
until docker compose exec -T mysql mysqladmin ping -h 127.0.0.1 -uroot -proot --silent >/dev/null 2>&1; do
  attempt=$((attempt + 1))
  if [ "$attempt" -ge 60 ]; then
    echo "MySQL 启动超时，请检查 Docker。"
    exit 1
  fi
  sleep 2
done

if ! curl --max-time 5 -fsS http://127.0.0.1:8080/api/content/culture >/dev/null 2>&1; then
  if lsof -nP -iTCP:8080 -sTCP:LISTEN >/dev/null 2>&1; then
    echo "8080 端口已有进程，但后端接口无响应。请先关闭旧后端后重试。"
    exit 1
  fi

  mvn -q -f backend/pom.xml package -DskipTests
  java -jar backend/target/folk-art-platform-0.1.0.jar &
  BACKEND_PID=$!

  echo "等待 Spring 后端启动..."
  attempt=0
  until curl --max-time 2 -fsS http://127.0.0.1:8080/api/content/culture >/dev/null 2>&1; do
    attempt=$((attempt + 1))
    if ! kill -0 "$BACKEND_PID" 2>/dev/null || [ "$attempt" -ge 60 ]; then
      echo "Spring 后端启动失败，请检查上方日志。"
      exit 1
    fi
    sleep 1
  done
else
  echo "复用已运行的 Spring 后端。"
fi

if ! curl --max-time 2 -fsS http://127.0.0.1:5173/ >/dev/null 2>&1; then
  if lsof -nP -iTCP:5173 -sTCP:LISTEN >/dev/null 2>&1; then
    echo "5173 端口已有进程，但前端页面无响应。请先关闭旧前端后重试。"
    exit 1
  fi

  if [ ! -d frontend/node_modules ]; then
    npm --prefix frontend install
  fi
  ./frontend/node_modules/.bin/vite --host 127.0.0.1 &
  FRONTEND_PID=$!

  attempt=0
  until curl --max-time 2 -fsS http://127.0.0.1:5173/ >/dev/null 2>&1; do
    attempt=$((attempt + 1))
    if ! kill -0 "$FRONTEND_PID" 2>/dev/null || [ "$attempt" -ge 30 ]; then
      echo "Vue 前端启动失败，请检查上方日志。"
      exit 1
    fi
    sleep 1
  done
else
  echo "复用已运行的 Vue 前端。"
fi

echo "项目已启动：http://localhost:5173"
if command -v open >/dev/null 2>&1; then
  open http://localhost:5173
fi
echo "按 Ctrl+C 停止本脚本启动的前后端；MySQL 会继续运行。"

if [ -n "$BACKEND_PID" ] && [ -n "$FRONTEND_PID" ]; then
  wait "$BACKEND_PID" "$FRONTEND_PID"
elif [ -n "$BACKEND_PID" ]; then
  wait "$BACKEND_PID"
elif [ -n "$FRONTEND_PID" ]; then
  wait "$FRONTEND_PID"
fi
