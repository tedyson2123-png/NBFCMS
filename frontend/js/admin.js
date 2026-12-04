// admin.js  –  admin portal shared utilities + dashboard logic
document.addEventListener('DOMContentLoaded', () => {
  requireAuth(['ADMIN','CASE_MANAGER','PROGRAM_MANAGER']);
  renderSidebarUser();
  initMobileMenu();
  if (document.getElementById('stats-total')) loadDashboard();
});

function renderSidebarUser() {
  const u = getUser();
  const el = document.getElementById('sidebar-username');
  const rl = document.getElementById('sidebar-role');
  if (el && u) el.textContent = u.fullName || u.username;
  if (rl && u) rl.textContent = u.role.replace(/_/g,' ');
  // Also update topbar user if present
  const tu = document.getElementById('topbar-user');
  if (tu && u) tu.textContent = (u.fullName || u.username) + ' (' + u.role + ')';
}

function initMobileMenu() {
  const toggle  = document.getElementById('menu-toggle');
  const sidebar = document.querySelector('.sidebar');
  if (!toggle || !sidebar) return;
  toggle.addEventListener('click', () => sidebar.classList.toggle('open'));
  document.addEventListener('click', (e) => {
    if (!sidebar.contains(e.target) && !toggle.contains(e.target)) {
      sidebar.classList.remove('open');
    }
  });
}

async function loadDashboard() {
  try {
    const summary = await api.getReportSummary();
    setText('stats-total',    summary.totalCases);
    setText('stats-pending',  summary.pendingCases);
    setText('stats-resolved', summary.resolvedCases);
    setText('stats-rejected', summary.rejectedCases);
  } catch {}

  try {
    const overdue = await api.getOverdueCases(7);
    setText('stats-overdue', overdue.length);
  } catch {}

  try {
    const cases = await api.getCases();
    const tbody = document.getElementById('recent-cases-body');
    if (!tbody) return;
    tbody.innerHTML = cases.slice(0, 10).map(c => `
      <tr>
        <td>${c.caseNumber}</td>
        <td>${c.beneficiaryName || '—'}</td>
        <td>${c.caseType}</td>
        <td><span class="badge badge-${c.status.toLowerCase()}">${c.status.replace(/_/g,' ')}</span></td>
        <td><span class="badge badge-${c.priorityLevel.toLowerCase()}">${c.priorityLevel}</span></td>
        <td>${formatDate(c.submittedAt)}</td>
        <td><a href="cases.html?id=${c.id}" class="btn btn-outline btn-sm">View</a></td>
      </tr>`).join('') || '<tr><td colspan="7" class="text-center text-muted">No cases yet.</td></tr>';
  } catch {}
}

function setText(id, val) {
  const el = document.getElementById(id);
  if (el) el.textContent = val ?? '—';
}

function formatDate(iso) {
  if (!iso) return '—';
  return new Date(iso).toLocaleDateString();
}

function statusBadge(s) {
  return `<span class="badge badge-${(s||'').toLowerCase()}">${(s||'').replace(/_/g,' ')}</span>`;
}
