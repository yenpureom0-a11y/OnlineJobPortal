/* Login and registration pages. */
(() => {
  const { api, me, ctx } = JP;
  const msg = document.getElementById('msg');
  const fail = t => { msg.className = 'form-message error'; msg.textContent = t; };

  // only allow redirects to a local page like apply.html?job_id=3
  const safeNext = () => {
    const n = new URLSearchParams(location.search).get('next');
    return n && /^[A-Za-z0-9_-]+\.html(\?[A-Za-z0-9_=&.%-]*)?$/.test(n) ? n : 'dashboard.html';
  };

  me().then(u => { if (u.loggedIn) location.replace(ctx + '/' + safeNext()); });

  const login = document.getElementById('loginForm');
  if (login) login.addEventListener('submit', async e => {
    e.preventDefault();
    msg.textContent = '';
    try {
      await api('/api/auth/login', { method: 'POST', data: Object.fromEntries(new FormData(login)) });
      location.href = ctx + '/' + safeNext();
    } catch (err) { fail(err.message); }
  });

  const reg = document.getElementById('registerForm');
  if (reg) {
    const sel = document.getElementById('roleSel');
    const box = document.getElementById('employerFields');
    const company = document.getElementById('companyName');
    sel.addEventListener('change', () => {
      const emp = sel.value === '2';
      box.classList.toggle('hidden', !emp);
      company.required = emp;
    });
    reg.addEventListener('submit', async e => {
      e.preventDefault();
      msg.textContent = '';
      try {
        await api('/api/auth/register', { method: 'POST', data: Object.fromEntries(new FormData(reg)) });
        location.href = ctx + '/' + safeNext();
      } catch (err) { fail(err.message); }
    });
  }
})();
