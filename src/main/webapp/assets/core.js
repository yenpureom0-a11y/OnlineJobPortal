/* Shared helpers: API calls, session state, navigation, toasts. */
(() => {
  const ctx = (() => { const p = location.pathname, i = p.indexOf('/', 1); return i > 0 ? p.slice(0, i) : ''; })();
  const esc = v => String(v ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));

  async function api(path, { method = 'GET', data } = {}) {
    const opt = { method, credentials: 'same-origin', headers: { 'X-Requested-With': 'XMLHttpRequest' } };
    if (data instanceof FormData) opt.body = data;
    else if (data) opt.body = new URLSearchParams(data);
    const res = await fetch(ctx + path, opt);
    let body = null;
    try { body = await res.json(); } catch (e) { /* non-JSON response */ }
    if (!res.ok) {
      const err = new Error((body && body.error) || `Request failed (${res.status})`);
      err.status = res.status;
      throw err;
    }
    return body;
  }

  let mePromise = null;
  const me = (force) => (mePromise = (!force && mePromise) || api('/api/auth/me').catch(() => ({ loggedIn: false })));

  function toast(msg, type = 'ok') {
    const t = document.createElement('div');
    t.className = `toast ${type}`;
    t.textContent = msg;
    document.body.appendChild(t);
    setTimeout(() => t.classList.add('show'), 10);
    setTimeout(() => { t.classList.remove('show'); setTimeout(() => t.remove(), 300); }, 3200);
  }

  const date = v => (v ? String(v).slice(0, 10) : '—');
  const money = v => (v == null || v === '' ? '—' : '₹' + Number(v).toLocaleString('en-IN'));
  const ROLES = { 1: 'Admin', 2: 'Employer', 3: 'Job Seeker' };

  async function renderNav() {
    const nav = document.getElementById('mainNav');
    if (!nav) return;
    const u = await me();
    const home = ctx + '/index.html';
    let html = `<a href="${home}#jobs">Find Jobs</a>`;
    if (u.loggedIn) {
      html += `<a href="${ctx}/dashboard.html" id="navDash">Dashboard<span class="badge-dot" id="navBadge" hidden></span></a>` +
              `<span class="nav-user">${esc(u.name)}</span><button class="nav-link-btn" id="logoutBtn">Log out</button>`;
    } else {
      html += `<a href="${ctx}/login.html">Log in</a><a href="${ctx}/register.html" class="nav-cta">Create Account</a>`;
    }
    nav.innerHTML = html;
    document.getElementById('logoutBtn')?.addEventListener('click', async () => {
      try { await api('/api/auth/logout', { method: 'POST', data: {} }); } finally { location.href = home; }
    });
    if (u.loggedIn) {
      api('/api/notifications').then(n => {
        if (n.unread > 0) {
          const b = document.getElementById('navBadge');
          if (b) { b.hidden = false; b.textContent = n.unread; }
        }
      }).catch(() => {});
    }
  }

  window.JP = { ctx, api, esc, me, toast, date, money, ROLES, renderNav };
  document.addEventListener('DOMContentLoaded', renderNav);
})();
