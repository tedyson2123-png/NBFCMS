// tracking.js  –  public case tracking page
document.addEventListener('DOMContentLoaded', () => {
  const form      = document.getElementById('track-form');
  const resultBox = document.getElementById('track-result');
  if (!form) return;

  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    resultBox.innerHTML = '<div class="spinner"></div>';

    const input = form.trackInput.value.trim();
    if (!input) { resultBox.innerHTML = '<p class="text-muted text-center">Enter a tracking ID or case number.</p>'; return; }

    try {
      let data;
      if (input.startsWith('CASE-')) {
        data = await api.trackByCaseNumber(input);
      } else {
        data = await api.trackByTrackingId(input);
      }
      resultBox.innerHTML = renderCaseCard(data);
    } catch (err) {
      resultBox.innerHTML = `<div class="alert alert-error">${err.message || 'No case found for that ID.'}</div>`;
    }
  });
});

function statusBadge(s) {
  return `<span class="badge badge-${s.toLowerCase()}">${s.replace(/_/g,' ')}</span>`;
}

function renderCaseCard(c) {
  const responses = (c.responses || []).map(r => `
    <div class="response-item" style="border-left:3px solid #1a73e8;padding:.6rem .9rem;margin:.6rem 0;background:#f8f9fa;border-radius:0 6px 6px 0">
      <div style="font-size:.8rem;color:#5f6368;">${r.responderName} &bull; ${formatDate(r.respondedAt)}</div>
      <div style="margin-top:.3rem">${r.message}</div>
    </div>`).join('') || '<p class="text-muted">No responses yet.</p>';

  return `
  <div class="card">
    <div class="d-flex justify-between align-center mb-1">
      <h3>${c.subject}</h3>
      ${statusBadge(c.status)}
    </div>
    <div class="d-flex gap-2" style="font-size:.85rem;color:#5f6368;flex-wrap:wrap;margin-bottom:1rem">
      <span>📋 Case: <strong>${c.caseNumber}</strong></span>
      <span>🏷️ Type: <strong>${c.caseType}</strong></span>
      <span>⚡ Priority: <strong>${c.priorityLevel}</strong></span>
      <span>📅 Submitted: <strong>${formatDate(c.submittedAt)}</strong></span>
      ${c.programName ? `<span>📌 Program: <strong>${c.programName}</strong></span>` : ''}
    </div>
    <p style="margin-bottom:1rem">${c.description}</p>
    <h4 style="margin-bottom:.5rem">Responses</h4>
    ${responses}
  </div>`;
}

function formatDate(iso) {
  if (!iso) return 'N/A';
  return new Date(iso).toLocaleString();
}
