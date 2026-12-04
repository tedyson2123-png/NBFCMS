// auth.js  –  login / logout / session helpers
const TOKEN_KEY = 'nbfcms_token';
const USER_KEY  = 'nbfcms_user';

// ── Storage helpers ─────────────────────────────────────────────────────────

function saveSession(data) {
  localStorage.setItem(TOKEN_KEY, data.token);
  localStorage.setItem(USER_KEY, JSON.stringify({
    username: data.username,
    fullName: data.fullName,
    role:     data.role
  }));
}

function clearSession() {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(USER_KEY);
}

function getUser() {
  const raw = localStorage.getItem(USER_KEY);
  return raw ? JSON.parse(raw) : null;
}

function isLoggedIn() { return !!localStorage.getItem(TOKEN_KEY); }

// ── Path helpers ─────────────────────────────────────────────────────────────
// Compute the correct path to login.html relative to the current page so the
// redirect works whether the page is at the root or inside a sub-folder
// (e.g. /admin/dashboard.html needs '../login.html').

function loginPath() {
  const depth = location.pathname.split('/').length - 2; // segments below root
  return depth > 0 ? '../'.repeat(depth) + 'login.html' : 'login.html';
}

function dashboardPath(role) {
  const depth = location.pathname.split('/').length - 2;
  const prefix = depth > 0 ? '../'.repeat(depth) : '';
  if (role === 'ADMIN' || role === 'CASE_MANAGER' || role === 'PROGRAM_MANAGER') {
    return prefix + 'admin/dashboard.html';
  }
  return prefix + 'officer/dashboard.html';
}

// ── Guards ───────────────────────────────────────────────────────────────────

/**
 * Call at the top of every protected page.
 * Redirects to login.html if the user is not authenticated or lacks the
 * required role.  Pass an empty array to allow any authenticated role.
 */
function requireAuth(allowedRoles = []) {
  if (!isLoggedIn()) {
    window.location.replace(loginPath());
    return;
  }
  if (allowedRoles.length) {
    const user = getUser();
    if (!user || !allowedRoles.includes(user.role)) {
      // Logged in but wrong role — send back to their own dashboard
      window.location.replace(dashboardPath(user ? user.role : ''));
    }
  }
}

function logout() {
  clearSession();
  window.location.replace(loginPath());
}

// ── Login page handler ───────────────────────────────────────────────────────

document.addEventListener('DOMContentLoaded', () => {
  const form = document.getElementById('login-form');
  if (!form) return;

  // If the user is already authenticated, skip the login page entirely.
  if (isLoggedIn()) {
    const user = getUser();
    window.location.replace(dashboardPath(user ? user.role : ''));
    return;
  }

  const errEl = document.getElementById('login-error');
  const btn   = form.querySelector('button[type=submit]');

  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    errEl.style.display = 'none';
    errEl.textContent   = '';
    errEl.classList.remove('error-credentials', 'error-disabled');
    btn.disabled        = true;
    btn.textContent     = 'Signing in…';

    const username = form.username.value.trim();
    const password = form.password.value;

    // Basic client-side check before hitting the server
    if (!username || !password) {
      errEl.textContent   = 'Please enter both username and password.';
      errEl.style.display = 'block';
      btn.disabled        = false;
      btn.textContent     = 'Sign In';
      return;
    }

    try {
      const data = await api.login(username, password);
      saveSession(data);
      window.location.replace(dashboardPath(data.role));
    } catch (err) {
      // Surface the exact server message (disabled / wrong password / locked)
      const msg = err.message || 'Login failed. Please check your credentials.';
      errEl.textContent   = msg;
      errEl.style.display = 'block';

      // Apply CSS class to give a distinct colour for disabled vs wrong password
      errEl.classList.remove('error-credentials', 'error-disabled');
      errEl.classList.add(err.status === 403 ? 'error-disabled' : 'error-credentials');
    } finally {
      btn.disabled    = false;
      btn.textContent = 'Sign In';
    }
  });
});
