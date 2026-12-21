(() => {
  'use strict';

  const TOKEN_KEY = 'pulsehub_jwt_token';

  const state = {
    token: localStorage.getItem(TOKEN_KEY) || '',
    currentUserId: null,
    currentUser: null,
    activeView: 'feed',
    feedMode: 'page', // 'page' | 'cursor' | 'keyword'
    page: {
      current: 1,
      size: 10,
      total: 0,
      pages: 1,
      keyword: '',
      records: []
    },
    cursor: {
      lastId: null,
      size: 10,
      hasMore: true,
      records: []
    },
    keywordList: [],
    likesMap: {}, // postId -> count (client cache after toggleLike)
    activeDetailPost: null,
    logs: []
  };

  // ---------- DOM Helpers ----------
  const $ = (id) => document.getElementById(id);

  function el(tag, className, text) {
    const node = document.createElement(tag);
    if (className) node.className = className;
    if (text !== undefined && text !== null) node.textContent = String(text);
    return node;
  }

  // 后端对帖子/评论入库时执行了 HtmlUtils.htmlEscape(...)，
  // 这里先还原 HTML 实体，再统一通过 textContent 安全渲染，避免二次转义同时杜绝 XSS。
  const decodeEntityBox = document.createElement('textarea');
  function decodeHtmlEntities(str) {
    if (str === null || str === undefined) return '';
    decodeEntityBox.innerHTML = String(str);
    return decodeEntityBox.value;
  }

  function showToast(message, type = 'info') {
    const stack = $('toastStack');
    const toast = el('div', `toast ${type}`, message);
    stack.appendChild(toast);
    setTimeout(() => {
      toast.remove();
    }, 3400);
  }

  // ---------- JWT Decode ----------
  function parseJwtPayload(token) {
    try {
      const parts = token.split('.');
      if (parts.length !== 3) return null;
      const base64 = parts[1].replace(/-/g, '+').replace(/_/g, '/');
      const padded = base64.padEnd(base64.length + ((4 - (base64.length % 4)) % 4), '=');
      const json = decodeURIComponent(
        atob(padded)
          .split('')
          .map((c) => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2))
          .join('')
      );
      return JSON.parse(json);
    } catch {
      return null;
    }
  }

  function isTokenExpired(payload) {
    if (!payload || !payload.exp) return false;
    return Date.now() >= payload.exp * 1000;
  }

  function syncTokenState() {
    if (!state.token) {
      state.currentUserId = null;
      state.currentUser = null;
      return false;
    }
    const payload = parseJwtPayload(state.token);
    if (!payload || isTokenExpired(payload)) {
      clearAuth();
      return false;
    }
    const uid = Number(payload.sub);
    state.currentUserId = Number.isFinite(uid) ? uid : null;
    return true;
  }

  function setToken(token) {
    state.token = token;
    localStorage.setItem(TOKEN_KEY, token);
    syncTokenState();
  }

  function clearAuth() {
    state.token = '';
    state.currentUserId = null;
    state.currentUser = null;
    localStorage.removeItem(TOKEN_KEY);
    renderAuthUI();
  }

  // ---------- API Client & Inspector ----------
  function addLog(entry) {
    state.logs.unshift(entry);
    if (state.logs.length > 60) {
      state.logs.pop();
    }
    $('logCountBadge').textContent = String(state.logs.length);
    if (state.activeView === 'inspector') {
      renderLogs();
    }
  }

  async function apiFetch(path, options = {}) {
    const {
      method = 'GET',
      body = undefined,
      requireAuth = true,
      silent401 = false
    } = options;

    const headers = {};
    if (body !== undefined) {
      headers['Content-Type'] = 'application/json';
    }
    if (requireAuth && state.token) {
      headers['Authorization'] = `Bearer ${state.token}`;
    }

    const start = performance.now();
    let httpStatus = 0;
    let payload = null;

    try {
      const response = await fetch(path, {
        method,
        headers,
        body: body !== undefined ? JSON.stringify(body) : undefined
      });
      httpStatus = response.status;
      const text = await response.text();
      try {
        payload = text ? JSON.parse(text) : null;
      } catch {
        payload = { rawText: text };
      }

      const durationMs = Math.round(performance.now() - start);
      const safeRequestBody =
        body && typeof body === 'object' && 'password' in body
          ? { ...body, password: '***' }
          : (body ?? null);
      addLog({
        time: new Date().toLocaleTimeString(),
        method,
        path,
        httpStatus,
        hasAuthHeader: Boolean(headers['Authorization']),
        requestBody: safeRequestBody,
        responseBody: payload,
        durationMs
      });

      if (httpStatus === 401) {
        clearAuth();
        if (!silent401) {
          showToast(payload?.msg || '未登录或 Token 已过期，请重新登录', 'warn');
          openModal('authModal');
        }
        return { ok: false, httpStatus, code: 401, msg: payload?.msg || '未登录', data: null, raw: payload };
      }

      // HealthController returns { code: 200, message: "ok for main" } instead of Result.msg
      const code = payload && typeof payload.code === 'number' ? payload.code : httpStatus;
      const msg = payload?.msg || payload?.message || (response.ok ? 'success' : `HTTP ${httpStatus}`);
      const ok = response.ok && code === 200;

      return {
        ok,
        httpStatus,
        code,
        msg,
        data: payload && 'data' in payload ? payload.data : payload,
        raw: payload
      };
    } catch (err) {
      const durationMs = Math.round(performance.now() - start);
      addLog({
        time: new Date().toLocaleTimeString(),
        method,
        path,
        httpStatus: 0,
        hasAuthHeader: Boolean(headers['Authorization']),
        requestBody: body ?? null,
        responseBody: { networkError: err.message },
        durationMs
      });
      return {
        ok: false,
        httpStatus: 0,
        code: 0,
        msg: `网络错误：${err.message}`,
        data: null,
        raw: null
      };
    }
  }

  // ---------- Modals ----------
  function openModal(id) {
    $(id).classList.remove('hidden');
  }

  function closeModal(id) {
    $(id).classList.add('hidden');
  }

  document.querySelectorAll('[data-close-modal]').forEach((btn) => {
    btn.addEventListener('click', () => closeModal(btn.dataset.closeModal));
  });

  document.querySelectorAll('.modal-backdrop').forEach((backdrop) => {
    backdrop.addEventListener('click', (e) => {
      if (e.target === backdrop) {
        closeModal(backdrop.id);
      }
    });
  });

  document.addEventListener('keydown', (e) => {
    if (e.key !== 'Escape') return;
    const order = ['authModal', 'postEditorModal', 'postDetailModal'];
    for (const id of order) {
      if (!$(id).classList.contains('hidden')) {
        closeModal(id);
        break;
      }
    }
  });

  // ---------- Auth UI & Actions ----------
  function renderAuthUI() {
    const userBar = $('userBar');
    const authBanner = $('authBanner');
    const profileBox = $('currentProfileBox');
    const transferFromUser = $('transferFromUser');

    userBar.innerHTML = '';

    if (!state.token || !state.currentUserId) {
      authBanner.classList.remove('hidden');
      const loginBtn = el('button', 'btn btn-primary btn-sm', '登录 / 注册');
      loginBtn.addEventListener('click', () => openModal('authModal'));
      userBar.appendChild(loginBtn);

      profileBox.innerHTML = '';
      profileBox.appendChild(el('span', 'muted-text', '未登录，请点击右上角登录'));
      transferFromUser.textContent = '未登录（需先登录获取 UserContext）';
      return;
    }

    authBanner.classList.add('hidden');

    const displayName = state.currentUser?.username || `用户 #${state.currentUserId}`;
    const chip = el('div', 'user-chip');
    chip.appendChild(el('span', 'user-avatar', displayName.slice(0, 1).toUpperCase()));
    chip.appendChild(el('span', null, `${displayName} (#${state.currentUserId})`));
    userBar.appendChild(chip);

    const logoutBtn = el('button', 'btn btn-secondary btn-sm', '退出');
    logoutBtn.addEventListener('click', () => {
      clearAuth();
      state.page.records = [];
      state.cursor.records = [];
      state.keywordList = [];
      renderFeedList();
      renderHotFallback('未登录，请先登录');
      showToast('已退出登录', 'info');
    });
    userBar.appendChild(logoutBtn);

    // Sidebar profile box
    profileBox.innerHTML = '';
    const rows = [
      ['用户 ID', `#${state.currentUserId}`],
      ['用户名', state.currentUser?.username || '加载中...'],
      ['邮箱', state.currentUser?.email || '-']
    ];
    const jwtPayload = parseJwtPayload(state.token);
    if (jwtPayload?.exp) {
      rows.push(['Token 过期', new Date(jwtPayload.exp * 1000).toLocaleString()]);
    }
    rows.forEach(([k, v]) => {
      const row = el('div', 'profile-row');
      row.appendChild(el('span', 'muted-text', k));
      row.appendChild(el('strong', null, v));
      profileBox.appendChild(row);
    });

    transferFromUser.textContent = `${displayName} (userId = ${state.currentUserId})`;
  }

  async function loadCurrentUserProfile() {
    if (!state.currentUserId) return;
    const res = await apiFetch(`/api/users/${state.currentUserId}`, { silent401: true });
    if (res.ok && res.data) {
      state.currentUser = res.data;
      renderAuthUI();
    }
  }

  async function checkHealth() {
    const dot = $('healthDot');
    const txt = $('healthText');
    dot.className = 'status-dot';
    txt.textContent = '检测中...';

    const res = await apiFetch('/api/health', { silent401: true });
    if (res.ok) {
      dot.className = 'status-dot ok';
      txt.textContent = `正常 (${res.raw?.message || 'ok'})`;
    } else if (res.httpStatus === 401) {
      dot.className = 'status-dot';
      txt.textContent = '需登录后检测';
    } else {
      dot.className = 'status-dot err';
      txt.textContent = `异常 (${res.code})`;
    }
  }

  // Auth modal tabs
  document.querySelectorAll('[data-auth-tab]').forEach((btn) => {
    btn.addEventListener('click', () => {
      document.querySelectorAll('[data-auth-tab]').forEach((b) => b.classList.remove('active'));
      btn.classList.add('active');
      const tab = btn.dataset.authTab;
      $('loginForm').classList.toggle('hidden', tab !== 'login');
      $('registerForm').classList.toggle('hidden', tab !== 'register');
    });
  });

  $('loginForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const username = $('loginUsername').value.trim();
    const password = $('loginPassword').value;
    const res = await apiFetch('/api/users/login', {
      method: 'POST',
      body: { username, password },
      requireAuth: false
    });
    if (!res.ok || typeof res.data !== 'string') {
      showToast(res.msg || '登录失败', 'error');
      return;
    }
    setToken(res.data);
    closeModal('authModal');
    showToast('登录成功，JWT 已保存', 'success');
    await afterLoginSuccess();
  });

  $('registerForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const username = $('regUsername').value.trim();
    const email = $('regEmail').value.trim();
    const password = $('regPassword').value;
    const autoLogin = $('autoLoginAfterRegister').checked;

    const res = await apiFetch('/api/users', {
      method: 'POST',
      body: { username, email, password },
      requireAuth: false
    });
    if (!res.ok) {
      showToast(res.msg || '注册失败', 'error');
      return;
    }
    showToast(`注册成功：${res.data?.username} (#${res.data?.id})`, 'success');

    if (autoLogin) {
      const loginRes = await apiFetch('/api/users/login', {
        method: 'POST',
        body: { username, password },
        requireAuth: false
      });
      if (loginRes.ok && typeof loginRes.data === 'string') {
        setToken(loginRes.data);
        closeModal('authModal');
        await afterLoginSuccess();
        return;
      }
    }
    document.querySelector('[data-auth-tab="login"]').click();
    $('loginUsername').value = username;
  });

  async function afterLoginSuccess() {
    renderAuthUI();
    await Promise.all([
      loadCurrentUserProfile(),
      checkHealth(),
      refreshCurrentFeed(true),
      loadHotPosts()
    ]);
  }

  // ---------- View Navigation ----------
  document.querySelectorAll('.nav-tab').forEach((tab) => {
    tab.addEventListener('click', () => {
      const view = tab.dataset.view;
      state.activeView = view;
      document.querySelectorAll('.nav-tab').forEach((t) => t.classList.toggle('active', t === tab));
      document.querySelectorAll('.view-section').forEach((s) => {
        s.classList.toggle('active', s.id === `view-${view}`);
      });
      if (view === 'inspector') {
        renderLogs();
      }
    });
  });

  // ---------- Feed Mode & Loading ----------
  function setFeedMode(mode) {
    state.feedMode = mode;
    document.querySelectorAll('.mode-btn').forEach((b) => b.classList.toggle('active', b.dataset.mode === mode));

    $('keywordGroup').classList.toggle('hidden', mode === 'cursor');
    $('pageSizeGroup').classList.toggle('hidden', mode === 'keyword');

    const hintMap = {
      page: '当前接口：GET /api/posts?current=...&size=...&keyword=...（分页查询，支持关键词过滤）',
      cursor: '当前接口：GET /api/posts/cursor?lastId=...&size=...（深分页游标加载，按 id 倒序无 OFFSET 扫描）',
      keyword: '当前接口：GET /api/posts/getByKeyword?keyword=...（轻量快搜，仅返回 id 与 title）'
    };
    $('modeHint').textContent = hintMap[mode];

    refreshCurrentFeed(true);
  }

  document.querySelectorAll('.mode-btn').forEach((btn) => {
    btn.addEventListener('click', () => setFeedMode(btn.dataset.mode));
  });

  async function refreshCurrentFeed(reset = false) {
    if (!state.token) {
      renderFeedList();
      return;
    }

    const keyword = $('searchKeywordInput').value.trim();
    const size = Number($('pageSizeSelect').value) || 10;

    if (state.feedMode === 'page') {
      if (reset) state.page.current = 1;
      state.page.size = size;
      state.page.keyword = keyword;

      const params = new URLSearchParams({
        current: String(state.page.current),
        size: String(state.page.size)
      });
      if (keyword) params.set('keyword', keyword);

      const res = await apiFetch(`/api/posts?${params.toString()}`);
      if (!res.ok) {
        showToast(res.msg || '加载分页帖子失败', 'error');
        return;
      }
      const pageData = res.data || {};
      state.page.records = Array.isArray(pageData.records) ? pageData.records : [];
      state.page.total = Number(pageData.total || 0);
      state.page.current = Number(pageData.current || state.page.current);
      state.page.pages = Math.max(1, Number(pageData.pages || Math.ceil(state.page.total / state.page.size) || 1));
      renderFeedList();
      return;
    }

    if (state.feedMode === 'cursor') {
      if (reset) {
        state.cursor.lastId = null;
        state.cursor.records = [];
        state.cursor.hasMore = true;
      }
      state.cursor.size = size;
      const params = new URLSearchParams({ size: String(size) });
      if (state.cursor.lastId !== null) {
        params.set('lastId', String(state.cursor.lastId));
      }
      const res = await apiFetch(`/api/posts/cursor?${params.toString()}`);
      if (!res.ok) {
        showToast(res.msg || '游标加载失败', 'error');
        return;
      }
      const list = Array.isArray(res.data) ? res.data : [];
      if (reset) {
        state.cursor.records = list;
      } else {
        const existingIds = new Set(state.cursor.records.map((p) => p.id));
        list.forEach((p) => {
          if (!existingIds.has(p.id)) state.cursor.records.push(p);
        });
      }
      state.cursor.hasMore = list.length >= size;
      if (list.length > 0) {
        state.cursor.lastId = list[list.length - 1].id;
      }
      renderFeedList();
      return;
    }

    if (state.feedMode === 'keyword') {
      const params = new URLSearchParams();
      if (keyword) params.set('keyword', keyword);
      const queryStr = params.toString();
      const res = await apiFetch(`/api/posts/getByKeyword${queryStr ? '?' + queryStr : ''}`);
      if (!res.ok) {
        showToast(res.msg || '关键词检索失败', 'error');
        return;
      }
      state.keywordList = Array.isArray(res.data) ? res.data : [];
      renderFeedList();
    }
  }

  function renderFeedList() {
    const container = $('postList');
    const paginationBar = $('paginationBar');
    const cursorBar = $('cursorBar');
    container.innerHTML = '';

    if (!state.token) {
      paginationBar.classList.add('hidden');
      cursorBar.classList.add('hidden');
      container.appendChild(el('div', 'empty-state', '请先登录以加载帖子广场数据'));
      return;
    }

    let items = [];
    if (state.feedMode === 'page') {
      items = state.page.records;
      paginationBar.classList.remove('hidden');
      cursorBar.classList.add('hidden');
      $('paginationInfo').textContent = `第 ${state.page.current} / ${state.page.pages} 页（共 ${state.page.total} 条）`;
      $('prevPageBtn').disabled = state.page.current <= 1;
      $('nextPageBtn').disabled = state.page.current >= state.page.pages;
    } else if (state.feedMode === 'cursor') {
      items = state.cursor.records;
      paginationBar.classList.add('hidden');
      cursorBar.classList.remove('hidden');
      $('cursorInfo').textContent =
        state.cursor.lastId !== null
          ? `已加载 ${items.length} 条 · 当前游标 lastId = ${state.cursor.lastId}`
          : `已加载 ${items.length} 条`;
      $('loadMoreCursorBtn').disabled = !state.cursor.hasMore;
      $('loadMoreCursorBtn').textContent = state.cursor.hasMore ? '加载更多 (Cursor)' : '已到底部';
    } else {
      items = state.keywordList;
      paginationBar.classList.add('hidden');
      cursorBar.classList.add('hidden');
    }

    if (!items.length) {
      container.appendChild(el('div', 'empty-state', '暂无符合条件的帖子，试试发布第一篇帖子吧！'));
      return;
    }

    items.forEach((post) => {
      const card = el('article', 'post-card');

      const top = el('div', 'post-card-top');
      const meta = el('div', 'post-meta');
      meta.appendChild(el('span', 'tag tag-indigo', `#${post.id}`));

      if (post.userId !== null && post.userId !== undefined) {
        const isMine = post.userId === state.currentUserId;
        meta.appendChild(
          el('span', isMine ? 'tag tag-emerald' : 'tag tag-slate', isMine ? `作者 #${post.userId} (我)` : `作者 #${post.userId}`)
        );
      }

      if (post.status !== null && post.status !== undefined) {
        meta.appendChild(
          el('span', post.status === 1 ? 'tag tag-emerald' : 'tag tag-amber', post.status === 1 ? '已发布' : `状态 ${post.status}`)
        );
      }

      top.appendChild(meta);
      card.appendChild(top);

      const title = el('h3', 'post-title', decodeHtmlEntities(post.title || '(无标题)'));
      title.addEventListener('click', () => openPostDetail(post.id));
      card.appendChild(title);

      const actions = el('div', 'post-card-actions');
      const leftBtns = el('div', 'post-action-group');

      const detailBtn = el('button', 'btn btn-secondary btn-sm', '查看详情 & 评论');
      detailBtn.addEventListener('click', () => openPostDetail(post.id));
      leftBtns.appendChild(detailBtn);

      const likeCount = state.likesMap[post.id];
      const likeBtn = el('button', 'btn btn-like btn-sm');
      likeBtn.appendChild(el('span', null, '♥ 点赞'));
      const countBadge = el('span', 'like-count', likeCount !== undefined ? String(likeCount) : '·');
      likeBtn.appendChild(countBadge);
      likeBtn.addEventListener('click', async () => {
        const newCount = await togglePostLike(post.id);
        if (newCount !== null) {
          countBadge.textContent = String(newCount);
        }
      });
      leftBtns.appendChild(likeBtn);

      actions.appendChild(leftBtns);

      if (post.userId === state.currentUserId) {
        const ownerBtns = el('div', 'post-action-group');
        const editBtn = el('button', 'btn btn-ghost btn-sm', '编辑');
        editBtn.addEventListener('click', () => openEditPost(post.id));
        const delBtn = el('button', 'btn btn-danger btn-sm', '删除');
        delBtn.addEventListener('click', () => deletePost(post.id));
        ownerBtns.appendChild(editBtn);
        ownerBtns.appendChild(delBtn);
        actions.appendChild(ownerBtns);
      }

      card.appendChild(actions);
      container.appendChild(card);
    });
  }

  $('refreshFeedBtn').addEventListener('click', () => refreshCurrentFeed(true));
  $('searchKeywordInput').addEventListener('keydown', (e) => {
    if (e.key === 'Enter') {
      e.preventDefault();
      refreshCurrentFeed(true);
    }
  });
  $('pageSizeSelect').addEventListener('change', () => refreshCurrentFeed(true));
  $('prevPageBtn').addEventListener('click', () => {
    if (state.page.current > 1) {
      state.page.current -= 1;
      refreshCurrentFeed(false);
    }
  });
  $('nextPageBtn').addEventListener('click', () => {
    if (state.page.current < state.page.pages) {
      state.page.current += 1;
      refreshCurrentFeed(false);
    }
  });
  $('loadMoreCursorBtn').addEventListener('click', () => refreshCurrentFeed(false));

  // ---------- Create / Edit / Delete / Like / Detail / Comments ----------
  $('newPostBtn').addEventListener('click', () => {
    if (!state.token) {
      openModal('authModal');
      return;
    }
    $('editorPostId').value = '';
    $('postEditorTitle').textContent = '发布新帖';
    $('savePostBtn').textContent = '发布帖子';
    $('editorPostTitle').value = '';
    $('editorPostContent').value = '';
    openModal('postEditorModal');
  });

  async function openEditPost(postId) {
    const res = await apiFetch(`/api/posts/${postId}`);
    if (!res.ok || !res.data) {
      showToast(res.msg || '获取帖子详情失败', 'error');
      return;
    }
    $('editorPostId').value = String(res.data.id);
    $('postEditorTitle').textContent = `编辑帖子 #${res.data.id}`;
    $('savePostBtn').textContent = '保存修改';
    $('editorPostTitle').value = decodeHtmlEntities(res.data.title);
    $('editorPostContent').value = decodeHtmlEntities(res.data.content);
    openModal('postEditorModal');
  }

  $('postEditorForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const postId = $('editorPostId').value;
    const title = $('editorPostTitle').value.trim();
    const content = $('editorPostContent').value.trim();

    if (!title || !content) {
      showToast('标题和正文不能为空', 'warn');
      return;
    }

    const isEdit = Boolean(postId);
    const res = await apiFetch(isEdit ? `/api/posts/${postId}` : '/api/posts', {
      method: isEdit ? 'PUT' : 'POST',
      body: { title, content }
    });

    if (!res.ok) {
      showToast(res.msg || (isEdit ? '编辑失败' : '发帖失败'), 'error');
      return;
    }

    closeModal('postEditorModal');
    showToast(isEdit ? '帖子已更新' : `发布成功 (#${res.data?.id})`, 'success');
    await refreshCurrentFeed(true);

    if (isEdit && state.activeDetailPost?.id === Number(postId) && !$('postDetailModal').classList.contains('hidden')) {
      await openPostDetail(Number(postId));
    }
  });

  async function deletePost(postId) {
    if (!window.confirm(`确定要物理删除帖子 #${postId} 及其评论吗？`)) return;
    const res = await apiFetch(`/api/posts/${postId}`, { method: 'DELETE' });
    if (!res.ok) {
      showToast(res.msg || '删除失败', 'error');
      return;
    }
    showToast(`已删除帖子 #${postId}`, 'success');
    if (state.activeDetailPost?.id === postId) {
      closeModal('postDetailModal');
    }
    await refreshCurrentFeed(true);
  }

  async function togglePostLike(postId) {
    const res = await apiFetch(`/api/posts/${postId}/like`, { method: 'POST' });
    if (!res.ok) {
      showToast(res.msg || '点赞操作失败（请确认 Redis 服务是否已启动）', 'error');
      return null;
    }
    const count = Number(res.data ?? 0);
    state.likesMap[postId] = count;
    showToast(`操作成功，当前点赞数：${count}`, 'success');
    return count;
  }

  async function openPostDetail(postId) {
    if (!state.token) {
      openModal('authModal');
      return;
    }
    const res = await apiFetch(`/api/posts/${postId}`);
    if (!res.ok || !res.data) {
      showToast(res.msg || '加载帖子详情失败', 'error');
      return;
    }
    const post = res.data;
    state.activeDetailPost = post;

    $('detailPostIdTag').textContent = `#${post.id}`;
    $('detailAuthorTag').textContent =
      post.userId === state.currentUserId ? `作者 #${post.userId} (我)` : `作者 #${post.userId}`;
    $('detailStatusTag').textContent = post.status === 1 ? '已发布' : `状态 ${post.status}`;
    $('detailPostTitle').textContent = decodeHtmlEntities(post.title);
    $('detailPostContent').textContent = decodeHtmlEntities(post.content);

    const cachedLike = state.likesMap[post.id];
    $('detailLikeCount').textContent = cachedLike !== undefined ? String(cachedLike) : '·';

    const ownerActions = $('detailOwnerActions');
    ownerActions.innerHTML = '';
    if (post.userId === state.currentUserId) {
      const editBtn = el('button', 'btn btn-secondary btn-sm', '编辑帖子');
      editBtn.addEventListener('click', () => openEditPost(post.id));
      const delBtn = el('button', 'btn btn-danger btn-sm', '删除帖子');
      delBtn.addEventListener('click', () => deletePost(post.id));
      ownerActions.appendChild(editBtn);
      ownerActions.appendChild(delBtn);
    }

    $('commentInput').value = '';
    openModal('postDetailModal');
    await loadComments(post.id);
  }

  $('detailLikeBtn').addEventListener('click', async () => {
    if (!state.activeDetailPost) return;
    const count = await togglePostLike(state.activeDetailPost.id);
    if (count !== null) {
      $('detailLikeCount').textContent = String(count);
      renderFeedList();
    }
  });

  async function loadComments(postId) {
    const listEl = $('commentList');
    listEl.innerHTML = '';
    listEl.appendChild(el('div', 'muted-box', '加载评论中...'));

    const res = await apiFetch(`/api/posts/${postId}/comments`);
    listEl.innerHTML = '';
    if (!res.ok) {
      listEl.appendChild(el('div', 'muted-box', res.msg || '评论加载失败'));
      return;
    }

    const comments = Array.isArray(res.data) ? res.data : [];
    $('commentCountText').textContent = `(${comments.length})`;

    if (!comments.length) {
      listEl.appendChild(el('div', 'muted-box', '暂无评论，快来抢沙发吧！'));
      return;
    }

    comments.forEach((c) => {
      const item = el('div', 'comment-item');
      const meta = el('div', 'comment-meta');
      meta.appendChild(el('span', 'tag', `评论 #${c.id}`));
      meta.appendChild(
        el('span', c.userId === state.currentUserId ? 'tag tag-emerald' : 'tag tag-slate', `用户 #${c.userId}`)
      );
      item.appendChild(meta);
      item.appendChild(el('div', 'comment-text', decodeHtmlEntities(c.content)));
      listEl.appendChild(item);
    });
  }

  $('refreshCommentsBtn').addEventListener('click', () => {
    if (state.activeDetailPost) loadComments(state.activeDetailPost.id);
  });

  $('commentForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    if (!state.activeDetailPost) return;
    const text = $('commentInput').value.trim();
    if (!text) return;

    const postId = state.activeDetailPost.id;
    const res = await apiFetch(`/api/posts/${postId}/comments`, {
      method: 'POST',
      body: { postId, comment: text }
    });
    if (!res.ok) {
      showToast(res.msg || '发表评论失败', 'error');
      return;
    }
    $('commentInput').value = '';
    showToast('评论发表成功', 'success');
    await loadComments(postId);
  });

  // ---------- 24h Hot List (Graceful Fallback) ----------
  function renderHotFallback(reasonText) {
    const container = $('hotListContainer');
    container.innerHTML = '';
    const box = el('div', 'degrade-box');
    box.appendChild(el('strong', null, '24h 热榜暂未就绪（已友好降级）'));
    box.appendChild(
      el(
        'div',
        null,
        `后端 GET /api/posts/hot 尚未实现或暂不可用（${reasonText}）。待 W7 Redis ZSet 热榜接口完成后点击右上角“刷新”即可自动展示。`
      )
    );
    container.appendChild(box);
  }

  async function loadHotPosts() {
    if (!state.token) {
      renderHotFallback('等待登录');
      return;
    }
    const res = await apiFetch('/api/posts/hot', { silent401: true });
    if (!res.ok || !Array.isArray(res.data)) {
      renderHotFallback(`${res.code || res.httpStatus} · ${res.msg}`);
      return;
    }

    const container = $('hotListContainer');
    container.innerHTML = '';
    if (!res.data.length) {
      container.appendChild(el('div', 'muted-box', '暂无 24h 热门帖子'));
      return;
    }

    const list = el('div', 'hot-list');
    res.data.forEach((item, index) => {
      const postId = item.id ?? item.postId;
      const row = el('div', 'hot-item');
      row.appendChild(el('span', index < 3 ? 'hot-rank top' : 'hot-rank', String(index + 1)));
      row.appendChild(el('span', 'hot-title', decodeHtmlEntities(item.title || `帖子 #${postId}`)));
      const score = item.score ?? item.likes ?? item.hotScore;
      if (score !== undefined && score !== null) {
        row.appendChild(el('span', 'hot-score', String(score)));
      }
      if (postId) {
        row.addEventListener('click', () => openPostDetail(postId));
      }
      list.appendChild(row);
    });
    container.appendChild(list);
  }

  $('refreshHotBtn').addEventListener('click', loadHotPosts);

  // ---------- User Lookup ----------
  $('lookupUserForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const uid = Number($('lookupUserIdInput').value);
    const out = $('lookupUserResult');
    out.classList.remove('hidden');
    out.textContent = '查询中...';

    const res = await apiFetch(`/api/users/${uid}`);
    out.innerHTML = '';
    if (!res.ok || !res.data) {
      out.textContent = `查询失败 (${res.code})：${res.msg}`;
      return;
    }
    const u = res.data;
    [
      ['ID', `#${u.id}`],
      ['用户名', u.username],
      ['邮箱', u.email],
      ['注册时间', u.createdAt || '-']
    ].forEach(([k, v]) => {
      const r = el('div', 'profile-row');
      r.appendChild(el('span', 'muted-text', k));
      r.appendChild(el('strong', null, v));
      out.appendChild(r);
    });
  });

  // ---------- Lab: Wallet Transfer ----------
  $('transferForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    if (!state.token) {
      openModal('authModal');
      return;
    }
    const userId = Number($('transferToUserId').value);
    const balance = Number($('transferAmount').value);
    const mockerror = $('transferMockError').checked;

    const panel = $('transferResultPanel');
    panel.className = 'result-panel';
    panel.classList.remove('hidden');
    panel.textContent = '请求处理中...';

    const res = await apiFetch(`/api/wallets/transfer?mockerror=${mockerror}`, {
      method: 'POST',
      body: { userId, balance }
    });

    panel.innerHTML = '';
    if (res.ok && res.data) {
      panel.classList.add('success');
      panel.appendChild(el('strong', null, '转账成功（事务已提交）'));
      panel.appendChild(
        el(
          'div',
          null,
          `转出方钱包 #${res.data.id}（userId=${res.data.userId}）当前余额：${res.data.balance}`
        )
      );
      showToast('转账成功', 'success');
    } else {
      panel.classList.add('error');
      panel.appendChild(el('strong', null, `转账失败（code=${res.code}）`));
      panel.appendChild(el('div', null, res.msg || '请求未通过'));
      if (mockerror) {
        panel.appendChild(el('div', 'muted-text', '提示：已开启 mockerror=true，可检查数据库确认余额未发生变化（@Transactional 已回滚）。'));
      }
      showToast(res.msg || '转账失败', 'error');
    }
  });

  // ---------- Lab: Coupon Seckill ----------
  $('couponForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    if (!state.token) {
      openModal('authModal');
      return;
    }
    const couponId = Number($('couponIdInput').value);
    const concurrency = Number($('couponConcurrencySelect').value) || 1;
    const panel = $('couponResultPanel');
    panel.className = 'result-panel';
    panel.classList.remove('hidden');
    panel.textContent = `正在向 POST /api/coupon/${couponId}/seckill 发送 ${concurrency} 个请求...`;

    const start = performance.now();
    const tasks = Array.from({ length: concurrency }, (_, idx) =>
      apiFetch(`/api/coupon/${couponId}/seckill`, { method: 'POST' }).then((r) => ({ idx: idx + 1, ...r }))
    );
    const results = await Promise.all(tasks);
    const elapsed = Math.round(performance.now() - start);

    const okCount = results.filter((r) => r.ok).length;
    const failCount = results.length - okCount;

    panel.innerHTML = '';
    panel.classList.add(okCount > 0 ? 'success' : 'error');

    const summary = el('div', 'batch-summary');
    summary.appendChild(el('span', 'tag tag-slate', `总请求 ${results.length}`));
    summary.appendChild(el('span', 'tag tag-emerald', `成功 ${okCount}`));
    summary.appendChild(el('span', 'tag tag-rose', `失败 ${failCount}`));
    summary.appendChild(el('span', 'tag tag-indigo', `耗时 ${elapsed}ms`));
    panel.appendChild(summary);

    const list = el('div', 'batch-list');
    results.forEach((r) => {
      const row = el('div', 'batch-item');
      const left = el('span', null, `#${r.idx} · code=${r.code} (HTTP ${r.httpStatus})`);
      const rightText = r.ok && r.data
        ? `抢购成功 · orderId=${r.data.id ?? '-'}, coupon_id=${r.data.coupon_id ?? couponId}, userId=${r.data.userId ?? '-'}`
        : r.msg;
      const right = el('span', null, rightText);
      row.appendChild(left);
      row.appendChild(right);
      list.appendChild(row);
    });
    panel.appendChild(list);
  });

  // ---------- Inspector Logs ----------
  function renderLogs() {
    const container = $('inspectorList');
    container.innerHTML = '';
    if (!state.logs.length) {
      container.appendChild(el('div', 'empty-state', '暂无请求记录，操作任意功能即可在此查看完整报文'));
      return;
    }

    state.logs.forEach((log) => {
      const item = el('div', 'log-item');
      const summary = el('div', 'log-summary');
      const left = el('div', 'log-left');

      left.appendChild(el('span', 'tag tag-indigo', log.method));
      left.appendChild(el('span', 'log-url', log.path));

      const bizCode = log.responseBody && typeof log.responseBody.code === 'number' ? log.responseBody.code : log.httpStatus;
      const statusClass = log.httpStatus >= 200 && log.httpStatus < 300 && bizCode === 200 ? 'tag-emerald' : 'tag-rose';
      left.appendChild(el('span', `tag ${statusClass}`, `HTTP ${log.httpStatus} / code=${bizCode}`));
      left.appendChild(el('span', 'tag', log.hasAuthHeader ? 'Bearer JWT' : 'No Auth'));

      const right = el('span', 'muted-text', `${log.time} · ${log.durationMs}ms`);
      summary.appendChild(left);
      summary.appendChild(right);
      item.appendChild(summary);

      const pre = el(
        'pre',
        'log-json',
        JSON.stringify(
          {
            requestBody: log.requestBody,
            responseBody: log.responseBody
          },
          null,
          2
        )
      );
      item.appendChild(pre);
      container.appendChild(item);
    });
  }

  $('clearLogsBtn').addEventListener('click', () => {
    state.logs = [];
    $('logCountBadge').textContent = '0';
    renderLogs();
  });

  // ---------- Bind Global Buttons & Init ----------
  $('bannerLoginBtn').addEventListener('click', () => openModal('authModal'));
  $('healthBtn').addEventListener('click', checkHealth);

  async function init() {
    const loggedIn = syncTokenState();
    renderAuthUI();
    if (loggedIn) {
      await afterLoginSuccess();
    } else {
      renderHotFallback('等待登录');
      renderFeedList();
    }
  }

  init();
})();
