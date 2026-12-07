<script setup>
import { onMounted, reactive, ref } from 'vue';

const navigation = [
  { key: 'home', label: '首页' },
  { key: 'culture', label: '文化资讯' },
  { key: 'news', label: '民俗新闻' },
  { key: 'events', label: '民俗活动' }
];

const page = ref('home');
const cultureItems = ref([]);
const newsItems = ref([]);
const eventItems = ref([]);
const currentUser = ref(null);
const authMode = ref('');
const detailItem = ref(null);
const toast = ref('');
const loadError = ref('');
const form = reactive({ account: '', nickname: '', password: '', confirmPassword: '' });
const adminType = ref('culture');
const adminSection = ref('content');
const adminRegistrations = ref([]);
const adminStats = ref({});
const adminUsers = ref([]);
const registeredEventIds = ref([]);
const adminItems = ref([]);
const editingId = ref(null);
const adminForm = reactive({ category: '', region: '', mark: '民', tone: '#c66f50', date: '', status: '报名中', location: '', title: '', summary: '', content: '' });
let toastTimer;

async function request(url, options = {}) {
  const response = await fetch(url, { credentials: 'include', ...options });
  const body = response.status === 204 ? null : await response.json();
  if (!response.ok) throw new Error(body?.message || body?.detail || '请求失败，请稍后重试');
  return body;
}

async function loadContent() {
  try {
    const [culture, news, events] = await Promise.all([
      request('/api/content/culture'),
      request('/api/content/news'),
      request('/api/content/events')
    ]);
    cultureItems.value = culture;
    newsItems.value = news;
    eventItems.value = events;
    loadError.value = '';
  } catch {
    loadError.value = '内容暂时无法加载，请确认 MySQL 和 Spring 后端已经启动。';
  }
}

async function loadCurrentUser() {
  try {
    currentUser.value = await request('/api/auth/me');
    if (currentUser.value) await loadMyRegistrations();
  } catch {
    currentUser.value = null;
  }
}

function changePage(nextPage) {
  page.value = nextPage;
  if (nextPage === 'admin' && currentUser.value?.role === 'ADMIN') {
    if (adminSection.value === 'content') loadAdminItems();
    if (adminSection.value === 'registrations') loadAdminRegistrations();
    if (adminSection.value === 'stats') loadAdminStats();
    if (adminSection.value === 'users') loadAdminUsers();
  }
  window.scrollTo({ top: 0, behavior: 'smooth' });
}

function openAuth(mode) {
  Object.assign(form, { account: '', nickname: '', password: '', confirmPassword: '' });
  authMode.value = mode;
}

function closeAuth() {
  authMode.value = '';
}

function notify(message) {
  toast.value = message;
  window.clearTimeout(toastTimer);
  toastTimer = window.setTimeout(() => { toast.value = ''; }, 2400);
}

async function submitAuth() {
  const mode = authMode.value;
  if (mode === 'register' && form.password !== form.confirmPassword) {
    notify('两次输入的密码不一致');
    return;
  }

  try {
    const user = await request('/api/auth/' + mode, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        account: form.account,
        nickname: form.nickname,
        password: form.password
      })
    });
    currentUser.value = user;
    await loadMyRegistrations();
    closeAuth();
    notify(mode === 'register' ? '注册成功，欢迎来到民艺拾光' : '登录成功，欢迎回来');
  } catch (error) {
    notify(error.message);
  }
}

async function logout() {
  try {
    await request('/api/auth/logout', { method: 'POST' });
    currentUser.value = null;
    registeredEventIds.value = [];
    page.value = 'home';
    notify('已退出登录');
  } catch (error) {
    notify(error.message);
  }
}

function showDetail(item) {
  detailItem.value = item;
}

async function loadMyRegistrations() {
  try {
    registeredEventIds.value = await request('/api/events/my-registrations');
  } catch {
    registeredEventIds.value = [];
  }
}

async function registerEvent(item) {
  if (!currentUser.value) {
    detailItem.value = null;
    notify('请先登录后报名');
    openAuth('login');
    return;
  }
  try {
    const result = await request('/api/events/' + item.id + '/registrations', { method: 'POST' });
    if (!registeredEventIds.value.includes(item.id)) registeredEventIds.value.push(item.id);
    notify(result.message);
  } catch (error) {
    notify(error.message);
  }
}

async function cancelEventRegistration(item) {
  try {
    await request('/api/events/' + item.id + '/registrations', { method: 'DELETE' });
    registeredEventIds.value = registeredEventIds.value.filter(id => id !== item.id);
    notify('已取消报名');
  } catch (error) {
    notify(error.message);
  }
}

async function loadAdminRegistrations() {
  try {
    adminRegistrations.value = await request('/api/admin/registrations');
  } catch (error) {
    notify(error.message);
  }
}

async function loadAdminUsers() {
  try {
    adminUsers.value = await request('/api/admin/users');
  } catch (error) {
    notify(error.message);
  }
}

async function deleteAdminUser(user) {
  if (!window.confirm('确定删除用户“' + user.nickname + '”吗？该用户的报名记录也会删除。')) return;
  try {
    await request('/api/admin/users/' + user.id, { method: 'DELETE' });
    await Promise.all([loadAdminUsers(), loadAdminStats(), loadAdminRegistrations()]);
    notify('用户已删除');
  } catch (error) {
    notify(error.message);
  }
}

async function loadAdminStats() {
  try {
    adminStats.value = await request('/api/admin/stats');
  } catch (error) {
    notify(error.message);
  }
}

function selectAdminSection(section) {
  adminSection.value = section;
  if (section === 'content') loadAdminItems();
  if (section === 'registrations') loadAdminRegistrations();
  if (section === 'stats') loadAdminStats();
  if (section === 'users') loadAdminUsers();
}

async function loadAdminItems() {
  try {
    adminItems.value = await request('/api/admin/' + adminType.value);
  } catch (error) {
    notify(error.message);
  }
}

function resetAdminForm() {
  editingId.value = null;
  Object.assign(adminForm, { category: '', region: '', mark: '民', tone: '#c66f50', date: '', status: '报名中', location: '', title: '', summary: '', content: '' });
}

function selectAdminType(type) {
  adminType.value = type;
  resetAdminForm();
  loadAdminItems();
}

function editAdminItem(item) {
  resetAdminForm();
  editingId.value = item.id;
  Object.assign(adminForm, item);
}

async function saveAdminItem() {
  let payload;
  if (adminType.value === 'culture') {
    payload = { category: adminForm.category, region: adminForm.region, mark: adminForm.mark, tone: adminForm.tone, title: adminForm.title, summary: adminForm.summary, content: adminForm.content };
  } else if (adminType.value === 'news') {
    payload = { category: adminForm.category, date: adminForm.date, title: adminForm.title, summary: adminForm.summary, content: adminForm.content };
  } else {
    payload = { date: adminForm.date, status: adminForm.status, location: adminForm.location, mark: adminForm.mark, tone: adminForm.tone, category: adminForm.category, title: adminForm.title, summary: adminForm.summary, content: adminForm.content };
  }

  try {
    const path = '/api/admin/' + adminType.value + (editingId.value ? '/' + editingId.value : '');
    await request(path, { method: editingId.value ? 'PUT' : 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(payload) });
    resetAdminForm();
    await Promise.all([loadAdminItems(), loadContent()]);
    notify('内容已保存');
  } catch (error) {
    notify(error.message);
  }
}

async function deleteAdminItem(item) {
  if (!window.confirm('确定删除“' + item.title + '”吗？')) return;
  try {
    await request('/api/admin/' + adminType.value + '/' + item.id, { method: 'DELETE' });
    if (editingId.value === item.id) resetAdminForm();
    await Promise.all([loadAdminItems(), loadContent()]);
    notify('内容已删除');
  } catch (error) {
    notify(error.message);
  }
}

onMounted(() => {
  loadContent();
  loadCurrentUser();
});
</script>

<template>
  <div>
    <header class="site-header">
      <a class="brand" href="#" @click.prevent="changePage('home')">
        <span class="brand-mark">民</span>
        <span><strong>民艺拾光</strong><small>中国民俗艺术传承平台</small></span>
      </a>

      <nav class="main-nav" aria-label="主导航">
        <button v-for="item in navigation" :key="item.key"
          :class="{ active: page === item.key }" @click="changePage(item.key)">
          {{ item.label }}
        </button>
        <button v-if="currentUser?.role === 'ADMIN'" :class="{ active: page === 'admin' }" @click="changePage('admin')">内容管理</button>
      </nav>

      <div class="account-area">
        <template v-if="currentUser">
          <span class="welcome">你好，{{ currentUser.nickname }}</span>
          <span class="avatar">{{ currentUser.nickname.slice(0, 1) }}</span>
          <button class="text-button" @click="logout">退出</button>
        </template>
        <template v-else>
          <button class="text-button" @click="openAuth('login')">登录</button>
          <button class="button button-small" @click="openAuth('register')">注册</button>
        </template>
      </div>
    </header>

    <main class="page-shell">
      <p v-if="loadError" class="load-error">{{ loadError }}</p>

      <template v-if="page === 'home'">
        <section class="home-intro">
          <p class="eyebrow">民艺拾光</p>
          <h1>中国民俗艺术传承平台</h1>
          <p>民艺拾光面向关注传统文化的用户，集中展示各地民俗知识、传统技艺与地方风物，也记录民俗文化在当下的活动与传承情况。平台希望让民俗文化更容易被了解和关注，让传统文化走近日常生活。</p>
        </section>

        <section class="home-features">
          <h2>平台特色</h2>
          <div class="home-feature">
            <strong>文化资讯</strong>
            <p>围绕民间手艺、节庆习俗和地方风物进行介绍，呈现它们的历史来源、地域特色与生活意义，帮助用户认识不同地区的民俗文化。</p>
          </div>
          <div class="home-feature">
            <strong>民俗新闻</strong>
            <p>记录民俗相关的新闻动态和传承活动，展示各地民俗文化的保护、传播与发展情况，了解传统文化在当下的变化。</p>
          </div>
          <div class="home-feature">
            <strong>民俗活动</strong>
            <p>介绍民俗活动的主题、时间、地点等信息，让用户及时了解活动安排，发现身边的传统文化体验。</p>
          </div>
        </section>
      </template>

      <section v-else-if="page === 'culture'" class="listing-page">
        <div class="listing-heading"><p class="eyebrow">CULTURE NOTES</p><h1>文化资讯</h1><p>循着地方风物与民间手艺，读懂民俗里的生活智慧。</p></div>
        <div class="culture-grid">
          <article class="culture-card" v-for="item in cultureItems" :key="item.id">
            <div class="culture-illustration" :style="{ '--tone': item.tone }"><span class="art-stamp">{{ item.mark }}</span><small>{{ item.region }}</small></div>
            <div class="card-copy"><p class="card-kicker">{{ item.category }} <span>·</span> {{ item.region }}</p><h3>{{ item.title }}</h3>
              <p class="card-summary">{{ item.summary }}</p><button class="inline-link" @click="showDetail(item)">阅读故事 <span>↗</span></button>
            </div>
          </article>
        </div>
      </section>

      <section v-else-if="page === 'news'" class="listing-page">
        <div class="listing-heading"><p class="eyebrow">LATEST STORIES</p><h1>民俗新闻</h1><p>记录民俗活动与传承现场，让传统文化的当下被看见。</p></div>
        <div class="news-list news-list-large">
          <article class="news-row" v-for="item in newsItems" :key="item.id" @click="showDetail(item)">
            <span class="news-date">{{ item.date }}</span><span class="news-category">{{ item.category }}</span>
            <div><h3>{{ item.title }}</h3><p>{{ item.summary }}</p></div><span class="row-arrow">↗</span>
          </article>
        </div>
      </section>

      <section v-else-if="page === 'admin' && currentUser?.role === 'ADMIN'" class="listing-page admin-page">
        <div class="listing-heading"><p class="eyebrow">ADMIN</p><h1>内容管理</h1><p>维护平台上的文化资讯、民俗新闻和活动信息。</p></div>
        <div class="admin-tabs admin-section-tabs">
          <button :class="{ active: adminSection === 'content' }" @click="selectAdminSection('content')">内容管理</button>
          <button :class="{ active: adminSection === 'registrations' }" @click="selectAdminSection('registrations')">报名记录</button>
          <button :class="{ active: adminSection === 'stats' }" @click="selectAdminSection('stats')">数据统计</button>
          <button :class="{ active: adminSection === 'users' }" @click="selectAdminSection('users')">用户管理</button>
        </div>

        <template v-if="adminSection === 'content'">
          <div class="admin-tabs">
            <button v-for="item in navigation.slice(1)" :key="item.key" :class="{ active: adminType === item.key }" @click="selectAdminType(item.key)">{{ item.label }}</button>
          </div>
          <div class="admin-layout">
            <form class="admin-form" @submit.prevent="saveAdminItem">
              <h2>{{ editingId ? '编辑内容' : '新增内容' }}</h2>
              <label v-if="adminType !== 'events'">类别<input v-model.trim="adminForm.category" required></label>
              <label v-if="adminType === 'culture'">地区<input v-model.trim="adminForm.region" required></label>
              <label v-if="adminType !== 'culture'">日期<input v-model.trim="adminForm.date" placeholder="例如：12月20日" required></label>
              <label v-if="adminType === 'events'">活动分类<input v-model.trim="adminForm.category" required></label>
              <label v-if="adminType === 'events'">状态<input v-model.trim="adminForm.status" placeholder="报名中" required></label>
              <label v-if="adminType === 'events'">地点<input v-model.trim="adminForm.location" required></label>
              <label v-if="adminType !== 'news'">展示文字<input v-model.trim="adminForm.mark" maxlength="20" required></label>
              <label v-if="adminType !== 'news'">展示颜色<input v-model.trim="adminForm.tone" placeholder="#c66f50" required></label>
              <label>标题<input v-model.trim="adminForm.title" required></label>
              <label>简介<input v-model.trim="adminForm.summary" required></label>
              <label>详细内容<textarea v-model.trim="adminForm.content" rows="4" required></textarea></label>
              <div class="admin-form-actions">
                <button class="button" type="submit">{{ editingId ? '保存修改' : '新增内容' }}</button>
                <button v-if="editingId" class="text-button" type="button" @click="resetAdminForm">取消编辑</button>
              </div>
            </form>
            <div class="admin-list">
              <article v-for="item in adminItems" :key="item.id" class="admin-item">
                <div><h3>{{ item.title }}</h3><p>{{ item.category }}<span v-if="item.region || item.location || item.date"> · {{ item.region || item.location || item.date }}</span></p><small>{{ item.summary }}</small></div>
                <div class="admin-item-actions"><button class="text-button" @click="editAdminItem(item)">编辑</button><button class="text-button admin-delete" @click="deleteAdminItem(item)">删除</button></div>
              </article>
              <p v-if="!adminItems.length" class="admin-empty">当前分类还没有内容。</p>
            </div>
          </div>
        </template>

        <section v-else-if="adminSection === 'registrations'" class="admin-list registration-list">
          <p class="admin-list-heading">报名记录：{{ adminRegistrations.length }} 人次</p>
          <article v-for="item in adminRegistrations" :key="item.id" class="admin-item">
            <div><h3>{{ item.eventTitle }} <small>（{{ item.eventCount }} 人报名）</small></h3><p>{{ item.eventDate }} · {{ item.nickname }}（{{ item.account }}）</p><small>{{ item.createdAt }}</small></div>
          </article>
          <p v-if="!adminRegistrations.length" class="admin-empty">暂时没有活动报名。</p>
        </section>

        <section v-else-if="adminSection === 'users'" class="admin-list user-list">
          <p class="admin-list-heading">注册用户：{{ adminUsers.length }} 人</p>
          <article v-for="user in adminUsers" :key="user.id" class="admin-item">
            <div><h3>{{ user.nickname }}</h3><p>账号：{{ user.account }}</p><small>注册时间：{{ user.createdAt }}</small></div>
            <div class="admin-item-actions"><button class="text-button admin-delete" @click="deleteAdminUser(user)">删除账号</button></div>
          </article>
          <p v-if="!adminUsers.length" class="admin-empty">暂无注册用户。</p>
        </section>

        <section v-else class="admin-stats">
          <article><span>注册用户</span><strong>{{ adminStats.users || 0 }}</strong></article>
          <article><span>文化资讯</span><strong>{{ adminStats.culture || 0 }}</strong></article>
          <article><span>民俗新闻</span><strong>{{ adminStats.news || 0 }}</strong></article>
          <article><span>民俗活动</span><strong>{{ adminStats.events || 0 }}</strong></article>
          <article><span>活动报名</span><strong>{{ adminStats.registrations || 0 }}</strong></article>
        </section>
      </section>

      <section v-else-if="page === 'events'" class="listing-page">
        <div class="listing-heading"><p class="eyebrow">MEET & EXPERIENCE</p><h1>民俗活动</h1><p>走近民间艺术，在亲手体验与真实相聚中感受民俗。</p></div>
        <div class="event-grid">
          <article class="event-card" v-for="item in eventItems" :key="item.id">
            <div class="event-art" :style="{ '--tone': item.tone }"><span class="event-date">{{ item.date }}</span><span class="event-mark">{{ item.mark }}</span><span class="event-status">{{ item.status }}</span></div>
            <div class="event-copy"><p class="card-kicker">{{ item.location }}</p><h3>{{ item.title }}</h3><p>{{ item.summary }}</p>
              <button class="inline-link" @click="showDetail(item)">了解活动 <span>↗</span></button>
            </div>
          </article>
        </div>
      </section>
    </main>

    <footer class="site-footer"><a class="brand brand-footer" href="#" @click.prevent="changePage('home')"><span class="brand-mark">民</span><span><strong>民艺拾光</strong><small>让民俗艺术继续生长</small></span></a><span>中国民俗艺术传承平台 · 演示版</span></footer>

    <div v-if="authMode" class="modal-backdrop" @click.self="closeAuth">
      <section class="auth-modal">
        <button class="modal-close" aria-label="关闭" @click="closeAuth">×</button>
        <div class="auth-emblem">民</div>
        <p class="eyebrow">{{ authMode === 'login' ? 'WELCOME BACK' : 'JOIN THE COMMUNITY' }}</p>
        <h2>{{ authMode === 'login' ? '欢迎回来' : '注册新账号' }}</h2>
        <p class="auth-subtitle">{{ authMode === 'login' ? '登录后继续探索民俗之美。' : '加入民艺拾光，一起发现身边的传统。' }}</p>
        <form @submit.prevent="submitAuth">
          <label>账号<input v-model.trim="form.account" autocomplete="username" placeholder="请输入账号" required></label>
          <label v-if="authMode === 'register'">昵称<input v-model.trim="form.nickname" placeholder="给自己取个名字" required></label>
          <label>密码<input v-model="form.password" type="password" :autocomplete="authMode === 'login' ? 'current-password' : 'new-password'" placeholder="至少 6 位密码" minlength="6" required></label>
          <label v-if="authMode === 'register'">确认密码<input v-model="form.confirmPassword" type="password" autocomplete="new-password" placeholder="再输入一次密码" minlength="6" required></label>
          <button class="button auth-submit" type="submit">{{ authMode === 'login' ? '登录' : '创建账号' }} <span>→</span></button>
        </form>
        <p class="auth-switch">{{ authMode === 'login' ? '还没有账号？' : '已经有账号？' }}
          <button @click="openAuth(authMode === 'login' ? 'register' : 'login')">{{ authMode === 'login' ? '立即注册' : '直接登录' }}</button>
        </p>
        <p class="demo-note">账号和密码由 Spring 后端保存到数据库</p>
      </section>
    </div>

    <div v-if="detailItem" class="modal-backdrop" @click.self="detailItem = null">
      <article class="detail-modal">
        <button class="modal-close" aria-label="关闭" @click="detailItem = null">×</button>
        <p class="eyebrow">民艺拾光 · {{ detailItem.category || '活动信息' }}</p>
        <h2>{{ detailItem.title }}</h2>
        <p class="detail-meta">{{ detailItem.region || detailItem.location || detailItem.date }}</p>
        <div class="detail-rule"></div><p class="detail-body">{{ detailItem.content || detailItem.summary }}</p>
        <button v-if="detailItem.location" class="button" @click="registeredEventIds.includes(detailItem.id) ? cancelEventRegistration(detailItem) : registerEvent(detailItem)">{{ registeredEventIds.includes(detailItem.id) ? '取消报名' : '我要报名' }}</button>
        <button class="button" @click="detailItem = null">我知道了</button>
      </article>
    </div>

    <div v-if="toast" class="toast">{{ toast }}</div>
  </div>
</template>
