// reports.js  –  admin reports page
document.addEventListener('DOMContentLoaded', async () => {
  requireAuth(['ADMIN','PROGRAM_MANAGER','CASE_MANAGER']);

  try {
    const s = await api.getReportSummary();

    setText('rpt-total',    s.totalCases);
    setText('rpt-resolved', s.resolvedCases);
    setText('rpt-pending',  s.pendingCases);
    setText('rpt-rejected', s.rejectedCases);
    setText('rpt-avg-days', s.averageResolutionDays != null ? s.averageResolutionDays.toFixed(1) + ' days' : '—');

    renderTable('tbl-by-type',     s.casesByType,     'Case Type',  'Count');
    renderTable('tbl-by-status',   s.casesByStatus,   'Status',     'Count');
    renderTable('tbl-by-priority', s.casesByPriority, 'Priority',   'Count');
    renderTable('tbl-by-program',  s.casesByProgram,  'Program',    'Count');

    // Wire export button with the full summary data
    const exportBtn = document.getElementById('export-csv-btn');
    if (exportBtn) {
      exportBtn.addEventListener('click', () => exportSummaryCSV(s));
    }
  } catch (err) {
    showAlert('Failed to load report: ' + err.message, 'error');
  }

  // Load overdue cases
  try {
    const overdue = await api.getOverdueCases(7);
    const tbody   = document.getElementById('overdue-body');
    if (!tbody) return;
    tbody.innerHTML = overdue.map(c => `
      <tr>
        <td>${c.caseNumber}</td>
        <td>${c.beneficiaryName || '—'}</td>
        <td>${c.subject}</td>
        <td><span class="badge badge-${c.status.toLowerCase()}">${c.status.replace(/_/g,' ')}</span></td>
        <td><span class="badge badge-${c.priorityLevel.toLowerCase()}">${c.priorityLevel}</span></td>
        <td style="color:#ea4335;font-weight:600">${daysSince(c.submittedAt)} days</td>
        <td><a href="../officer/case-details.html?caseId=${c.id}" class="btn btn-primary btn-sm">View</a></td>
      </tr>`).join('') || '<tr><td colspan="7" class="text-center text-muted">No overdue cases. 🎉</td></tr>';
  } catch {}
});

function setText(id, val) {
  const el = document.getElementById(id);
  if (el) el.textContent = val ?? '—';
}

function renderTable(tableId, dataMap, col1, col2) {
  const table = document.getElementById(tableId);
  if (!table || !dataMap) return;
  const rows = Object.entries(dataMap).map(([k, v]) =>
    `<tr><td>${k.replace(/_/g,' ')}</td><td>${v}</td></tr>`
  ).join('');
  table.innerHTML = `
    <thead><tr><th>${col1}</th><th>${col2}</th></tr></thead>
    <tbody>${rows || '<tr><td colspan="2" class="text-center text-muted">No data</td></tr>'}</tbody>`;
}

function daysSince(iso) {
  if (!iso) return '?';
  const ms = Date.now() - new Date(iso).getTime();
  return Math.floor(ms / 86400000);
}

function exportSummaryCSV(s) {
  const rows = [
    ['Metric', 'Value'],
    ['Total Cases', s.totalCases],
    ['Resolved Cases', s.resolvedCases],
    ['Pending Cases', s.pendingCases],
    ['Rejected Cases', s.rejectedCases],
    ['Avg Resolution Days', s.averageResolutionDays != null ? s.averageResolutionDays.toFixed(1) : ''],
    [],
    ['By Case Type', ''],
    ...Object.entries(s.casesByType || {}).map(([k, v]) => [k, v]),
    [],
    ['By Status', ''],
    ...Object.entries(s.casesByStatus || {}).map(([k, v]) => [k, v]),
    [],
    ['By Priority', ''],
    ...Object.entries(s.casesByPriority || {}).map(([k, v]) => [k, v]),
    [],
    ['By Program', ''],
    ...Object.entries(s.casesByProgram || {}).map(([k, v]) => [k, v]),
  ];

  const csv    = rows.map(r => r.map(c => `"${c}"`).join(',')).join('\n');
  const blob   = new Blob([csv], { type: 'text/csv' });
  const url    = URL.createObjectURL(blob);
  const a      = document.createElement('a');
  a.href       = url;
  a.download   = `nbfcms-report-${new Date().toISOString().slice(0,10)}.csv`;
  document.body.appendChild(a);
  a.click();
  document.body.removeChild(a);
  URL.revokeObjectURL(url);
}
