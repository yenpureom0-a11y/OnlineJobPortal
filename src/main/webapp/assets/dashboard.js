/* Dashboard for job seekers, employers and admins. */
(() => {
  const { api, esc, me, toast, date, money, ctx, ROLES } = JP;
  const panel = document.getElementById('panel');
  const side = document.getElementById('side');
  let user, meta = { categories: [] };

  const form = f => Object.fromEntries(new FormData(f));
  const empty = t => `<div class="empty-box">${t}</div>`;
  const pill = s => `<span class="pill ${esc(s)}">${esc(s || '—')}</span>`;
  const table = (heads, rows) => rows.length
    ? `<div class="tbl-wrap"><table class="tbl"><thead><tr>${heads.map(h => `<th>${h}</th>`).join('')}</tr></thead><tbody>${rows.join('')}</tbody></table></div>` : '';
  const title = (h, sub) => `<h2>${h}</h2>${sub ? `<p class="sub">${sub}</p>` : ''}`;
  const field = (label, name, val = '', extra = '') => `<label>${label}<input name="${name}" value="${esc(val)}" ${extra}></label>`;
  const wrap = fn => async (e) => { try { await fn(e); } catch (err) { toast(err.message, 'err'); } };
  const post = (path, data) => api(path, { method: 'POST', data });

  /* ---------------- job seeker ---------------- */
  async function applications() {
    const rows = await api('/api/applications');
    panel.innerHTML = title('My applications', 'Track the status of every job you applied for.') + (table(['Job', 'Company', 'Applied', 'Resume', 'Status', ''],
      rows.map(a => `<tr><td><b>${esc(a.job_title)}</b><div class="sub">${esc(a.location || '')} · ${esc(a.job_type || '')}</div></td><td>${esc(a.company_name || '—')}</td><td>${date(a.applied_at)}</td><td>${esc(a.resume_title || '—')}</td><td>${pill(a.application_status)}</td>
      <td>${a.application_status === 'Pending' ? `<button class="sm danger" data-withdraw="${a.application_id}">Withdraw</button>` : ''}</td></tr>`)) || empty('You have not applied for any jobs yet. <a href="index.html#jobs">Find jobs</a>'));
    panel.querySelectorAll('[data-withdraw]').forEach(b => b.onclick = wrap(async () => {
      if (!confirm('Withdraw this application?')) return;
      await post('/api/applications', { action: 'withdraw', application_id: b.dataset.withdraw });
      toast('Application withdrawn'); applications();
    }));
  }

  async function saved() {
    const rows = await api('/api/saved');
    panel.innerHTML = title('Saved jobs', 'Jobs you bookmarked to come back to.') + (table(['Job', 'Company', 'Saved', ''],
      rows.map(s => `<tr><td><b>${esc(s.job_title)}</b><div class="sub">${esc(s.location || '')} · ${esc(s.job_type || '')}</div></td><td>${esc(s.company_name || '—')}</td><td>${date(s.saved_at)}</td>
      <td class="row-actions"><a class="sm" href="apply.html?job_id=${s.job_id}">Apply</a><button class="sm danger" data-unsave="${s.job_id}">Remove</button></td></tr>`)) || empty('No saved jobs yet. Tap ♡ on a job to save it.'));
    panel.querySelectorAll('[data-unsave]').forEach(b => b.onclick = wrap(async () => { await post('/api/saved', { action: 'unsave', job_id: b.dataset.unsave }); saved(); }));
  }

  async function resumes() {
    const rows = await api('/api/resumes');
    panel.innerHTML = title('My resumes', 'Upload PDF, DOC or DOCX files (max 5 MB). Employers see a resume only when you apply with it.') +
      `<form class="panel card-form" id="upForm"><div class="grid2"><label>Title<input name="title" required maxlength="100" placeholder="e.g. Software Developer CV"></label><label>File<input type="file" name="file" accept=".pdf,.doc,.docx" required></label></div><button class="button primary" type="submit">Upload resume</button></form>` +
      (table(['Title', 'Uploaded', ''], rows.map(r => `<tr><td><b>${esc(r.resume_title)}</b></td><td>${date(r.uploaded_at)}</td>
      <td class="row-actions"><a class="sm" href="${ctx}/api/resumes?download=${r.resume_id}">Download</a><button class="sm danger" data-del="${r.resume_id}">Delete</button></td></tr>`)) || empty('No resumes uploaded yet.'));
    document.getElementById('upForm').onsubmit = wrap(async e => {
      e.preventDefault();
      await api('/api/resumes', { method: 'POST', data: new FormData(e.target) });
      toast('Resume uploaded'); resumes();
    });
    panel.querySelectorAll('[data-del]').forEach(b => b.onclick = wrap(async () => {
      if (!confirm('Delete this resume?')) return;
      await post('/api/resumes', { action: 'delete', resume_id: b.dataset.del }); toast('Resume deleted'); resumes();
    }));
  }

  const passwordForm = `<h3 style="margin-top:34px">Change password</h3><form class="panel" id="pwForm"><div class="grid2"><label>Current password<input type="password" name="current_password" required autocomplete="current-password"></label><label>New password (min 8)<input type="password" name="new_password" required minlength="8" autocomplete="new-password"></label></div><button class="button outline" type="submit">Update password</button></form>`;
  const bindPw = () => document.getElementById('pwForm').onsubmit = wrap(async e => {
    e.preventDefault(); await post('/api/profile', { action: 'password', ...form(e.target) }); e.target.reset(); toast('Password changed');
  });

  async function profile() {
    const p = await api('/api/profile');
    let fields;
    if (user.role_id === 3) {
      fields = `<div class="grid2">${field('Full name', 'name', p.name, 'required maxlength="100"')}${field('Phone', 'phone', p.phone, 'maxlength="15"')}
        ${field('Qualification', 'qualification', p.qualification, 'maxlength="150"')}${field('Experience (years)', 'experience', p.experience ?? 0, 'type="number" min="0" max="60"')}
        ${field('Date of birth', 'date_of_birth', date(p.date_of_birth) === '—' ? '' : date(p.date_of_birth), 'type="date"')}
        <label>Gender<select name="gender"><option value="">—</option>${['Male', 'Female', 'Other'].map(g => `<option ${p.gender === g ? 'selected' : ''}>${g}</option>`).join('')}</select></label>
        ${field('City', 'city', p.city, 'maxlength="100"')}${field('Expected salary (₹)', 'expected_salary', p.expected_salary ?? '', 'type="number" min="0"')}</div>${field('Address', 'address', p.address, 'maxlength="255"')}`;
    } else if (user.role_id === 2) {
      fields = `<div class="grid2">${field('Your name', 'name', p.name, 'required maxlength="100"')}${field('Phone', 'phone', p.phone, 'maxlength="15"')}
        ${field('Designation', 'designation', p.designation, 'maxlength="100"')}<label>Verification<input value="${esc(p.verification_status || 'Pending')}" disabled></label>
        ${field('Company name', 'company_name', p.company_name, 'required maxlength="150"')}${field('Industry', 'industry', p.industry, 'maxlength="100"')}
        ${field('Website', 'website', p.website, 'maxlength="200"')}${field('Company location', 'location', p.location, 'maxlength="150"')}</div>
        <label>About the company<textarea name="description" rows="4" maxlength="2000">${esc(p.description || '')}</textarea></label>`;
    } else {
      fields = `<div class="grid2">${field('Name', 'name', p.name, 'required maxlength="100"')}${field('Phone', 'phone', p.phone, 'maxlength="15"')}</div>`;
    }
    panel.innerHTML = title('My profile', esc(p.email)) + `<form class="panel" id="profForm">${fields}<button class="button primary" type="submit">Save profile</button></form>` + passwordForm;
    document.getElementById('profForm').onsubmit = wrap(async e => {
      e.preventDefault();
      await post('/api/profile', { action: 'update', ...form(e.target) });
      await me(true);
      await JP.renderNav();
      toast('Profile saved');
    });
    bindPw();
  }

  async function notifications() {
    const n = await api('/api/notifications');
    panel.innerHTML = title('Notifications') + `<div class="toolbar"><span class="sub">${n.unread} unread</span><button class="sm" id="readAll">Mark all as read</button></div>` +
      (n.items.length ? n.items.map(x => `<div class="notif ${x.is_read ? '' : 'unread'}"><b>${esc(x.title)}</b>${esc(x.message)}<br><small>${date(x.created_at)}</small></div>`).join('') : empty('No notifications yet.'));
    document.getElementById('readAll').onclick = wrap(async () => { await post('/api/notifications', { action: 'readall' }); const b = document.getElementById('navBadge'); if (b) b.hidden = true; notifications(); });
  }

  /* ---------------- employer ---------------- */
  async function myJobs() {
    const rows = await api('/api/jobs?mine=1');
    panel.innerHTML = `<div class="toolbar">${title('My jobs', 'Manage the positions you have posted.')}<button class="button primary" id="newJob">+ Post a job</button></div>` +
      (table(['Job', 'Type', 'Deadline', 'Status', 'Applicants', ''], rows.map(j => `<tr><td><b>${esc(j.job_title)}</b><div class="sub">${esc(j.location || '')}</div></td><td>${esc(j.job_type || '')}</td><td>${date(j.deadline)}</td><td>${pill(j.status)}</td><td>${j.applicants}</td>
      <td class="row-actions"><button class="sm" data-apps="${j.job_id}">Applicants</button><button class="sm" data-edit="${j.job_id}">Edit</button>
      <button class="sm" data-toggle="${j.job_id}" data-to="${/^(open|active)$/i.test(j.status || 'open') ? 'close' : 'reopen'}">${/^(open|active)$/i.test(j.status || 'open') ? 'Close' : 'Reopen'}</button></td></tr>`)) || empty('You have not posted any jobs yet.'));
    document.getElementById('newJob').onclick = () => jobForm();
    panel.querySelectorAll('[data-apps]').forEach(b => b.onclick = wrap(() => applicants(b.dataset.apps, rows.find(j => j.job_id == b.dataset.apps))));
    panel.querySelectorAll('[data-edit]').forEach(b => b.onclick = () => jobForm(rows.find(j => j.job_id == b.dataset.edit)));
    panel.querySelectorAll('[data-toggle]').forEach(b => b.onclick = wrap(async () => { await post('/api/jobs', { action: b.dataset.to, job_id: b.dataset.toggle }); toast('Job updated'); myJobs(); }));
  }

  function jobForm(j) {
    const v = k => (j && j[k] != null ? j[k] : '');
    panel.innerHTML = title(j ? 'Edit job' : 'Post a job', 'Fill in the details candidates will see.') +
      `<form class="panel" id="jobForm">${field('Job title', 'job_title', v('job_title'), 'required maxlength="150"')}
      <div class="grid2"><label>Category<select name="category_id"><option value="">—</option>${meta.categories.map(c => `<option value="${c.category_id}" ${v('category_id') == c.category_id ? 'selected' : ''}>${esc(c.category_name)}</option>`).join('')}</select></label>
      <label>Job type<select name="job_type" required>${['Full-time', 'Part-time', 'Internship', 'Contract'].map(t => `<option ${v('job_type') === t ? 'selected' : ''}>${t}</option>`).join('')}</select></label>
      ${field('Location', 'location', v('location'), 'required maxlength="100"')}${field('Experience required (years)', 'experience_required', v('experience_required') || 0, 'type="number" min="0" max="60"')}
      ${field('Minimum salary (₹)', 'salary_min', v('salary_min'), 'type="number" min="0"')}${field('Maximum salary (₹)', 'salary_max', v('salary_max'), 'type="number" min="0"')}
      ${field('Application deadline', 'deadline', date(v('deadline')) === '—' ? '' : date(v('deadline')), `type="date" min="${new Date().toISOString().slice(0, 10)}"`)}</div>
      <label>Description<textarea name="job_description" rows="7" required maxlength="5000">${esc(v('job_description'))}</textarea></label>
      <div class="row-actions"><button class="button primary" type="submit">${j ? 'Save changes' : 'Publish job'}</button><button class="button outline" type="button" id="cancel">Cancel</button></div></form>`;
    document.getElementById('cancel').onclick = () => myJobs();
    document.getElementById('jobForm').onsubmit = wrap(async e => {
      e.preventDefault();
      await post('/api/jobs', { action: j ? 'update' : 'create', ...(j ? { job_id: j.job_id } : {}), ...form(e.target) });
      toast(j ? 'Job updated' : 'Job published'); myJobs();
    });
  }

  const STATUSES = ['Pending', 'Reviewed', 'Shortlisted', 'Interview', 'Rejected', 'Hired'];
  async function applicants(jobId, job) {
    const rows = await api('/api/applications?job_id=' + jobId);
    panel.innerHTML = `<div class="toolbar">${title('Applicants', esc(job ? job.job_title : 'Job #' + jobId))}<button class="sm" id="back">← Back to jobs</button></div>` +
      (table(['Candidate', 'Profile', 'Cover letter', 'Resume', 'Status'], rows.map(a => `<tr><td><b>${esc(a.name)}</b><div class="sub">${esc(a.email)}<br>${esc(a.phone || '')}</div></td>
      <td>${esc(a.qualification || '—')}<div class="sub">${esc(a.experience ?? 0)} yrs · ${esc(a.city || '—')}<br>Expects ${esc(money(a.expected_salary))}</div></td>
      <td style="max-width:240px">${a.cover_letter ? `<details><summary>Read</summary><div style="white-space:pre-wrap">${esc(a.cover_letter)}</div></details>` : '—'}</td>
      <td>${a.resume_id ? `<a class="sm" href="${ctx}/api/resumes?download=${a.resume_id}">${esc(a.resume_title || 'Download')}</a>` : '—'}</td>
      <td><select data-st="${a.application_id}">${STATUSES.map(s => `<option ${a.application_status === s ? 'selected' : ''}>${s}</option>`).join('')}</select></td></tr>`)) || empty('No applications yet.'));
    document.getElementById('back').onclick = () => myJobs();
    panel.querySelectorAll('[data-st]').forEach(s => s.onchange = wrap(async () => { await post('/api/applications', { action: 'status', application_id: s.dataset.st, status: s.value }); toast('Status updated'); }));
  }

  /* ---------------- admin ---------------- */
  async function adminStats() {
    const s = await api('/api/admin?view=stats');
    const t = [['Total users', s.users], ['Job seekers', s.seekers], ['Employers', s.employers], ['Total jobs', s.jobs], ['Open jobs', s.open_jobs], ['Applications', s.applications]];
    panel.innerHTML = title('Overview') + `<div class="stat-grid">${t.map(([l, n]) => `<div class="stat"><b>${n}</b><span>${l}</span></div>`).join('')}</div>`;
  }
  async function adminUsers() {
    const rows = await api('/api/admin?view=users');
    panel.innerHTML = title('Users') + table(['Name', 'Email', 'Role', 'Status', 'Joined', ''], rows.map(u => {
      const blocked = /^blocked$/i.test(u.status || '');
      return `<tr><td>${esc(u.name)}</td><td>${esc(u.email)}</td><td>${esc(ROLES[u.role_id] || u.role_id)}</td><td>${pill(u.status)}</td><td>${date(u.created_at)}</td>
      <td>${u.user_id === user.user_id ? '' : `<button class="sm ${blocked ? '' : 'danger'}" data-u="${u.user_id}" data-to="${blocked ? 'active' : 'blocked'}">${blocked ? 'Activate' : 'Block'}</button>`}</td></tr>`;
    }));
    panel.querySelectorAll('[data-u]').forEach(b => b.onclick = wrap(async () => { await post('/api/admin', { action: 'user_status', user_id: b.dataset.u, status: b.dataset.to }); toast('User updated'); adminUsers(); }));
  }
  async function adminJobs() {
    const rows = await api('/api/admin?view=jobs');
    panel.innerHTML = title('All jobs') + table(['Job', 'Company', 'Status', 'Applicants', 'Posted', ''], rows.map(j => {
      const open = /^(open|active)$/i.test(j.status || 'open');
      return `<tr><td><b>${esc(j.job_title)}</b><div class="sub">${esc(j.location || '')}</div></td><td>${esc(j.company_name || '—')}</td><td>${pill(j.status)}</td><td>${j.applicants}</td><td>${date(j.created_at)}</td>
      <td><button class="sm ${open ? 'danger' : ''}" data-j="${j.job_id}" data-to="${open ? 'Closed' : 'Open'}">${open ? 'Close' : 'Reopen'}</button></td></tr>`;
    }));
    panel.querySelectorAll('[data-j]').forEach(b => b.onclick = wrap(async () => { await post('/api/admin', { action: 'job_status', job_id: b.dataset.j, status: b.dataset.to }); toast('Job updated'); adminJobs(); }));
  }

  /* ---------------- shell ---------------- */
  const TABS = {
    3: [['Applications', applications], ['Saved jobs', saved], ['Resumes', resumes], ['Profile', profile], ['Notifications', notifications]],
    2: [['My jobs', myJobs], ['Post a job', () => jobForm()], ['Profile', profile], ['Notifications', notifications]],
    1: [['Overview', adminStats], ['Users', adminUsers], ['Jobs', adminJobs], ['Profile', profile]]
  };

  (async () => {
    user = await me();
    if (!user.loggedIn) { location.replace(`${ctx}/login.html?next=dashboard.html`); return; }
    try { meta = await api('/api/meta'); } catch (e) { /* categories optional */ }
    const tabs = TABS[user.role_id] || [['Profile', profile]];
    side.innerHTML = `<h4>${esc((ROLES[user.role_id] || 'Account').toUpperCase())}</h4>` + tabs.map((t, i) => `<button data-tab="${i}">${t[0]}</button>`).join('');
    const open = i => {
      side.querySelectorAll('button').forEach(b => b.classList.toggle('active', b.dataset.tab == i));
      panel.innerHTML = '<div class="loading">Loading...</div>';
      Promise.resolve(tabs[i][1]()).catch(e => { panel.innerHTML = empty(esc(e.message)); });
    };
    side.onclick = e => { const b = e.target.closest('[data-tab]'); if (b) open(b.dataset.tab); };
    open(0);
  })();
})();
