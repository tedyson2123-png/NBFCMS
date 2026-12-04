// api.js  –  centralised HTTP client
const API_BASE = 'http://localhost:8080/api';

function getToken() { return localStorage.getItem('nbfcms_token'); }

async function request(method, path, body = null) {
  const headers = { 'Content-Type': 'application/json' };
  const token   = getToken();
  if (token) headers['Authorization'] = `Bearer ${token}`;

  const opts = { method, headers };
  if (body) opts.body = JSON.stringify(body);

  const res = await fetch(API_BASE + path, opts);
  if (res.status === 204) return null;

  const data = await res.json().catch(() => ({}));
  if (!res.ok) throw { status: res.status, message: data.message || 'Request failed' };
  return data;
}

const api = {
  get:    (path)        => request('GET',    path),
  post:   (path, body)  => request('POST',   path, body),
  put:    (path, body)  => request('PUT',    path, body),
  patch:  (path, body)  => request('PATCH',  path, body),
  delete: (path)        => request('DELETE', path),

  // Auth
  login: (username, password) =>
    request('POST', '/auth/login', { username, password }),

  // Public
  submitCase:        (data) => request('POST', '/public/cases', data),
  trackByTrackingId: (id)   => request('GET',  `/public/cases/track/${id}`),
  trackByCaseNumber: (num)  => request('GET',  `/public/cases/track/case/${num}`),

  // Cases
  getCases:            ()            => request('GET',   '/cases'),
  getCaseById:         (id)          => request('GET',   `/cases/${id}`),
  getCasesByStatus:    (status)      => request('GET',   `/cases/status/${status}`),
  updateCaseStatus:    (id, status)  => request('PATCH', `/cases/${id}/status`, { status }),
  deleteCase:          (id)          => request('DELETE',`/cases/${id}`),

  // Responses
  getResponses:  (caseId, internal = false) =>
    request('GET',  `/cases/${caseId}/responses?includeInternal=${internal}`),
  addResponse:   (caseId, data) =>
    request('POST', `/cases/${caseId}/responses`, data),

  // Assignments
  assignCase:   (caseId, officerId, notes) =>
    request('POST', `/assignments/cases/${caseId}/assign`, { officerId, notes }),
  getMyAssignments: () => request('GET', '/assignments/my'),

  // Resolutions
  resolveCase:         (caseId, data) => request('POST', `/cases/${caseId}/resolution`, data),
  getResolution:       (caseId)       => request('GET',  `/cases/${caseId}/resolution`),

  // Referrals
  createReferral:      (caseId, data) => request('POST', `/cases/${caseId}/referrals`, data),
  getReferralsByCase:  (caseId)       => request('GET',  `/cases/${caseId}/referrals`),
  getFollowUps:        ()             => request('GET',  '/referrals/follow-ups'),

  // Programs
  getActivePrograms: ()            => request('GET',    '/programs/active'),
  getAllPrograms:     ()            => request('GET',    '/programs'),
  getProgram:        (id)          => request('GET',    `/programs/${id}`),
  createProgram:     (data)        => request('POST',   '/programs', data),
  updateProgram:     (id, data)    => request('PUT',    `/programs/${id}`, data),
  deleteProgram:     (id)          => request('DELETE', `/programs/${id}`),
  getServices:       (programId)   => request('GET',    `/programs/${programId}/services`),
  addService:        (programId, d)=> request('POST',   `/programs/${programId}/services`, d),

  // Beneficiaries
  getBeneficiaries: ()         => request('GET',    '/beneficiaries'),
  getBeneficiary:   (id)       => request('GET',    `/beneficiaries/${id}`),
  createBeneficiary:(data)     => request('POST',   '/beneficiaries', data),
  updateBeneficiary:(id, data) => request('PUT',    `/beneficiaries/${id}`, data),

  // Reports
  getReportSummary: () => request('GET', '/reports/summary'),
  getOverdueCases:  (days = 7) => request('GET', `/reports/overdue?days=${days}`),

  // Users (admin)
  getUsers:     ()         => request('GET',    '/users'),
  getUsersByRole: (role)   => request('GET',    `/users/role/${role}`),
  createUser:   (data)     => request('POST',   '/users', data),
  updateUser:   (id, data) => request('PUT',    `/users/${id}`, data),
  toggleUser:   (id)       => request('PATCH',  `/users/${id}/toggle`),
  deleteUser:   (id)       => request('DELETE', `/users/${id}`),
};
