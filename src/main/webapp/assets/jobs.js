/* Home page: job search, filters, pagination and job detail dialog. */
(() => {
  const { api, esc, me, toast, date, money, ctx } = JP;
  const $ = id => document.getElementById(id);
  const list = $('jobList');
  let page = 1, jobs = [], user = { loggedIn: false }, timer = null;

  api('/api/meta').then(m => {
    $('cat').insertAdjacentHTML('beforeend', m.categories.map(c => `<option value="${c.category_id}">${esc(c.category_name)}</option>`).join(''));
  }).catch(() => {});

  const salary = j => (j.salary_min || j.salary_max) ? `${money(j.salary_min)} – ${money(j.salary_max)}` : 'Salary not listed';

  function card(j) {
    const savedBtn = user.role_id === 3 ? `<button class="save-btn ${j.saved ? 'on' : ''}" data-save="${j.job_id}" title="Save job">${j.saved ? '♥' : '♡'}</button>` : '';
    return `<article class="job-card" data-open="${j.job_id}"><div class="job-top"><span class="job-symbol">✧</span><span>${savedBtn}</span></div>
      <h3>${esc(j.job_title)}</h3><p class="company-line">${esc(j.company_name || 'Company')} · ${esc(j.location || 'Location not specified')}</p>
      <p class="job-description">${esc(j.job_description || '')}</p>
      <div class="job-meta"><span>▣ ${esc(j.job_type || '—')}</span><span>◷ ${esc(j.experience_required ?? 0)} yrs exp.</span></div>
      <div class="job-bottom"><span class="salary">${esc(salary(j))}</span><button class="text-button" data-open="${j.job_id}">View →</button></div></article>`;
  }

  function params() {
    const p = new URLSearchParams({ page, size: 9, sort: $('sort').value });
    [['q', 'q'], ['loc', 'location'], ['type', 'job_type'], ['cat', 'category_id'], ['maxExp', 'max_exp'], ['minSal', 'min_salary']]
      .forEach(([id, key]) => { const v = $(id).value.trim(); if (v) p.set(key, v); });
    return p;
  }

  async function load() {
    list.innerHTML = '<div class="loading">Loading opportunities...</div>';
    try {
      const r = await api('/api/jobs?' + params());
      jobs = r.jobs;
      list.innerHTML = jobs.length ? jobs.map(card).join('') : '<div class="empty">No matching jobs found. Try different keywords or clear the filters.</div>';
      const pages = Math.max(1, Math.ceil(r.total / r.size));
      $('pager').innerHTML = r.total > r.size
        ? `<button class="button outline" id="prev" ${page <= 1 ? 'disabled' : ''}>← Previous</button><span>Page ${r.page} of ${pages}</span><button class="button outline" id="next" ${page >= pages ? 'disabled' : ''}>Next →</button>` : '';
      $('apiHint').textContent = `${r.total} job${r.total === 1 ? '' : 's'} found.`;
    } catch (e) {
      list.innerHTML = `<div class="empty"><b>Could not load jobs.</b><br>${esc(e.message)}</div>`;
      $('pager').innerHTML = '';
    }
  }

  const reload = (resetPage = true) => { if (resetPage) page = 1; load(); };
  ['q', 'loc', 'maxExp', 'minSal'].forEach(id => $(id).addEventListener('input', () => { clearTimeout(timer); timer = setTimeout(reload, 350); }));
  ['type', 'cat', 'sort'].forEach(id => $(id).addEventListener('change', () => reload()));
  $('clearFilters').addEventListener('click', () => { ['q', 'loc', 'type', 'cat', 'maxExp', 'minSal'].forEach(id => $(id).value = ''); $('sort').value = 'newest'; reload(); });
  $('refreshJobs').addEventListener('click', () => reload(false));
  $('pager').addEventListener('click', e => {
    if (e.target.id === 'prev') { page--; load(); window.scrollTo({ top: $('jobs').offsetTop - 20, behavior: 'smooth' }); }
    if (e.target.id === 'next') { page++; load(); window.scrollTo({ top: $('jobs').offsetTop - 20, behavior: 'smooth' }); }
  });

  async function toggleSave(id, btn) {
    const on = btn.classList.contains('on');
    try {
      await api('/api/saved', { method: 'POST', data: { action: on ? 'unsave' : 'save', job_id: id } });
      btn.classList.toggle('on', !on);
      btn.textContent = on ? '♡' : '♥';
      const j = jobs.find(x => x.job_id === Number(id)); if (j) j.saved = on ? 0 : 1;
      toast(on ? 'Removed from saved jobs' : 'Job saved');
    } catch (e) { toast(e.message, 'err'); }
  }

  function openModal(id) {
    const j = jobs.find(x => x.job_id === Number(id));
    if (!j) return;
    const next = encodeURIComponent(`apply.html?job_id=${j.job_id}`);
    let action;
    if (!user.loggedIn) action = `<a class="button primary" href="${ctx}/login.html?next=${next}">Log in to apply</a>`;
    else if (user.role_id !== 3) action = '<span class="muted">Only job seeker accounts can apply.</span>';
    else if (j.applied) action = '<button class="button outline" disabled>Already applied ✓</button>';
    else action = `<a class="button primary" href="${ctx}/apply.html?job_id=${j.job_id}">Apply now →</a>`;
    $('jobModalBody').innerHTML = `<span class="eyebrow">${esc(j.category_name || 'OPPORTUNITY').toUpperCase()}</span><h2>${esc(j.job_title)}</h2>
      <p class="company-line">${esc(j.company_name || 'Company')} · ${esc(j.location || '')}</p>
      <div class="chips"><span class="chip">▣ ${esc(j.job_type || '—')}</span><span class="chip">◷ ${esc(j.experience_required ?? 0)} yrs experience</span><span class="chip">${esc(salary(j))}</span><span class="chip">Apply by ${esc(date(j.deadline))}</span></div>
      <div class="desc">${esc(j.job_description || 'No description provided.')}</div>
      <div class="modal-actions"><button class="button outline" id="closeModal" type="button">Close</button>${action}</div>`;
    $('jobModal').showModal();
  }

  list.addEventListener('click', e => {
    const s = e.target.closest('[data-save]');
    if (s) { e.stopPropagation(); toggleSave(s.dataset.save, s); return; }
    const o = e.target.closest('[data-open]');
    if (o) openModal(o.dataset.open);
  });
  $('jobModal').addEventListener('click', e => { if (e.target.id === 'closeModal' || e.target === $('jobModal')) $('jobModal').close(); });

  me().then(u => { user = u; load(); });
})();
