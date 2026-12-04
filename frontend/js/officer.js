// officer.js  –  field officer portal logic
document.addEventListener('DOMContentLoaded', () => {
  requireAuth(['FIELD_OFFICER','CASE_MANAGER']);
  renderSidebarUser();
  initMobileMenu();
  const page = document.body.dataset.page;
  if (page === 'dashboard')       loadOfficerDashboard();
  if (page === 'assigned-cases')  loadAssignedCases();
  if (page === 'case-details')    loadCaseDetails();
  if (page === 'resolutions')     loadResolutions();
  if (page === 'referrals')       loadReferrals();
  if (page === 'responses')       loadResponses();
});

function renderSidebarUser() {
  const u  = getUser();
  const el = document.getElementById('sidebar-username');
  const rl = document.getElementById('sidebar-role');
  if (el && u) el.textContent = u.fullName || u.username;
  if (rl && u) rl.textContent = u.role.replace(/_/g,' ');
}

function initMobileMenu() {
  const toggle  = document.getElementById('menu-toggle');
  const sidebar = document.querySelector('.sidebar');
  if (!toggle || !sidebar) return;
  toggle.addEventListener('click', () => sidebar.classList.toggle('open'));
}

async function loadOfficerDashboard() {
  try {
    const assignments = await api.getMyAssignments();
    setText('stats-assigned', assignments.length);
    const open = assignments.filter(a => a.feedbackCase?.status !== 'RESOLVED').length;
    setText('stats-open', open);
  } catch {}
}

async function loadAssignedCases() {
  const tbody = document.getElementById('cases-body');
  if (!tbody) return;
  try {
    const assignments = await api.getMyAssignments();
    tbody.innerHTML = assignments.map(a => {
      const c = a.feedbackCase || {};
      return `<tr>
        <td>${c.caseNumber || a.id}</td>
        <td>${c.subject || '—'}</td>
        <td><span class="badge badge-${(c.status||'').toLowerCase()}">${(c.status||'').replace(/_/g,' ')}</span></td>
        <td><span class="badge badge-${(c.priorityLevel||'').toLowerCase()}">${c.priorityLevel||'—'}</span></td>
        <td>${formatDate(a.assignedAt)}</td>
        <td><a href="case-details.html?caseId=${c.id}" class="btn btn-primary btn-sm">Open</a></td>
      </tr>`;
    }).join('') || '<tr><td colspan="6" class="text-center text-muted">No cases assigned.</td></tr>';
  } catch (err) {
    tbody.innerHTML = `<tr><td colspan="6" class="text-center text-muted">${err.message}</td></tr>`;
  }
}

async function loadCaseDetails() {
  const params = new URLSearchParams(location.search);
  const caseId = params.get('caseId');
  if (!caseId) return;

  try {
    const c = await api.getCaseById(caseId);
    setText('case-number',   c.caseNumber);
    setText('case-subject',  c.subject);
    setText('case-type',     c.caseType);
    setText('case-status',   c.status.replace(/_/g,' '));
    setText('case-priority', c.priorityLevel);
    setText('case-desc',     c.description);
    setText('case-program',  c.programName || '—');
    setText('beneficiary-name',  c.beneficiaryName || '—');
    setText('beneficiary-phone', c.beneficiaryPhone || '—');
    loadCaseResponses(caseId);
  } catch (err) {
    showAlert(err.message, 'error');
  }

  // Response form
  const resForm = document.getElementById('response-form');
  if (resForm) {
    resForm.addEventListener('submit', async (e) => {
      e.preventDefault();
      const btn = resForm.querySelector('[type=submit]');
      btn.disabled = true;
      try {
        await api.addResponse(caseId, {
          message:  resForm.message.value.trim(),
          internal: resForm.internal ? resForm.internal.checked : false
        });
        resForm.reset();
        loadCaseResponses(caseId);
      } catch (err) {
        showAlert(err.message, 'error');
      } finally { btn.disabled = false; }
    });
  }

  // Status update
  const statusForm = document.getElementById('status-form');
  if (statusForm) {
    statusForm.addEventListener('submit', async (e) => {
      e.preventDefault();
      try {
        await api.updateCaseStatus(caseId, statusForm.status.value);
        showAlert('Status updated.', 'success');
        setTimeout(() => location.reload(), 1000);
      } catch (err) { showAlert(err.message, 'error'); }
    });
  }
}

async function loadCaseResponses(caseId) {
  const container = document.getElementById('responses-list');
  if (!container) return;
  try {
    const responses = await api.getResponses(caseId, true);
    container.innerHTML = responses.map(r => `
      <div class="card" style="margin-bottom:.75rem;padding:.9rem 1.1rem">
        <div class="d-flex justify-between align-center">
          <strong>${r.responder?.fullName || 'Staff'}</strong>
          <span class="text-muted">${formatDate(r.respondedAt)}</span>
        </div>
        ${r.internal ? '<span class="badge badge-medium" style="font-size:.7rem">Internal</span>' : ''}
        <p style="margin-top:.4rem">${r.message}</p>
      </div>`).join('') || '<p class="text-muted">No responses yet.</p>';
  } catch {}
}

async function loadResolutions() {
  const params = new URLSearchParams(location.search);
  const caseId = params.get('caseId');
  const form   = document.getElementById('resolution-form');
  if (!form || !caseId) return;

  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    const btn = form.querySelector('[type=submit]');
    btn.disabled = true;
    try {
      await api.resolveCase(caseId, {
        summary:               form.summary.value.trim(),
        actionTaken:           form.actionTaken.value.trim(),
        beneficiarySatisfied:  form.satisfied ? form.satisfied.value === 'true' : null
      });
      showAlert('Case resolved successfully!', 'success');
      setTimeout(() => window.location.href = 'assigned-cases.html', 1500);
    } catch (err) { showAlert(err.message, 'error'); }
    finally { btn.disabled = false; }
  });
}

async function loadReferrals() {
  const params = new URLSearchParams(location.search);
  const caseId = params.get('caseId');
  const form   = document.getElementById('referral-form');
  if (!form || !caseId) return;

  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    const btn = form.querySelector('[type=submit]');
    btn.disabled = true;
    try {
      await api.createReferral(caseId, {
        referredToOrganization: form.organization.value.trim(),
        referredToContact:      form.contact.value.trim(),
        reason:                 form.reason.value.trim(),
        followUpRequired:       form.followUp ? form.followUp.checked : false,
        followUpNotes:          form.followUpNotes ? form.followUpNotes.value.trim() : null
      });
      showAlert('Referral created!', 'success');
      form.reset();
    } catch (err) { showAlert(err.message, 'error'); }
    finally { btn.disabled = false; }
  });
}

async function loadResponses() {
  const params = new URLSearchParams(location.search);
  const caseId = params.get('caseId');
  if (!caseId) return;
  loadCaseResponses(caseId);
}

function setText(id, val) {
  const el = document.getElementById(id);
  if (el) el.textContent = val ?? '—';
}

function formatDate(iso) {
  return iso ? new Date(iso).toLocaleString() : '—';
}
