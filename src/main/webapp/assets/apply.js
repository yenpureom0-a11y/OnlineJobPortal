/* Apply page: needs a logged-in job seeker. */
(() => {
  const { api, esc, me, toast, money, date, ctx } = JP;
  const $ = id => document.getElementById(id);
  const jobId = new URLSearchParams(location.search).get('job_id');
  const msg = $('msg');
  const NEW = 'new';

  (async () => {
    const u = await me();
    if (!u.loggedIn) { location.replace(`${ctx}/login.html?next=${encodeURIComponent('apply.html?job_id=' + jobId)}`); return; }
    if (u.role_id !== 3) { $('applyForm').innerHTML = '<p class="empty-box">Only job seeker accounts can apply for jobs.</p>'; return; }
    if (!/^\d+$/.test(jobId || '')) { $('applyForm').innerHTML = '<p class="empty-box">No job selected. <a href="index.html#jobs">Browse jobs</a></p>'; return; }
    try {
      const [j, resumes] = await Promise.all([api('/api/jobs?id=' + jobId), api('/api/resumes')]);
      $('jobSummary').innerHTML = `<b>${esc(j.job_title)}</b>${esc(j.company_name || '')} · ${esc(j.location || '')} · ${esc(j.job_type || '')}<br>${j.salary_min || j.salary_max ? esc(money(j.salary_min) + ' – ' + money(j.salary_max)) : 'Salary not listed'} · Apply by ${esc(date(j.deadline))}`;
      if (j.applied) { $('applyForm').innerHTML = '<p class="empty-box">You have already applied for this job. Track it in your <a href="dashboard.html">dashboard</a>.</p>'; return; }
      $('resumeSel').innerHTML = resumes.map(r => `<option value="${r.resume_id}">${esc(r.resume_title)}</option>`).join('') + `<option value="${NEW}">+ Upload a new resume</option>`;
      if (!resumes.length) { $('resumeSel').value = NEW; }
      toggleUpload();
    } catch (e) { $('applyForm').innerHTML = `<p class="empty-box">${esc(e.message)}</p>`; }
  })();

  function toggleUpload() { $('uploadBox').classList.toggle('hidden', $('resumeSel').value !== NEW); }
  $('resumeSel').addEventListener('change', toggleUpload);

  $('applyForm').addEventListener('submit', async e => {
    e.preventDefault();
    msg.textContent = '';
    const btn = $('submitBtn');
    btn.disabled = true;
    try {
      let resumeId = $('resumeSel').value;
      if (resumeId === NEW) {
        const file = $('newFile').files[0];
        const title = $('newTitle').value.trim();
        if (!file || !title) throw new Error('Enter a resume title and choose a file.');
        const fd = new FormData();
        fd.append('title', title);
        fd.append('file', file);
        resumeId = (await api('/api/resumes', { method: 'POST', data: fd })).resume_id;
      }
      await api('/api/applications', { method: 'POST', data: { action: 'apply', job_id: jobId, resume_id: resumeId, cover_letter: e.target.cover_letter.value } });
      toast('Application submitted!');
      setTimeout(() => location.href = ctx + '/dashboard.html', 900);
    } catch (err) {
      msg.className = 'form-message error';
      msg.textContent = err.message;
      btn.disabled = false;
    }
  });
})();
