// validation.js  –  reusable form validation helpers

function validateField(inputEl, rules = {}) {
  const group = inputEl.closest('.form-group');
  const errEl = group && group.querySelector('.field-error');
  const val   = inputEl.value.trim();
  let   msg   = '';

  if (rules.required && !val)              msg = rules.required === true ? 'This field is required.' : rules.required;
  else if (rules.minLength && val.length < rules.minLength) msg = `Minimum ${rules.minLength} characters.`;
  else if (rules.maxLength && val.length > rules.maxLength) msg = `Maximum ${rules.maxLength} characters.`;
  else if (rules.email && val && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(val)) msg = 'Enter a valid email address.';
  else if (rules.phone && val && !/^\+?[\d\s\-()]{7,15}$/.test(val))      msg = 'Enter a valid phone number.';
  else if (rules.pattern && !rules.pattern.test(val))                       msg = rules.patternMsg || 'Invalid format.';

  if (group) group.classList.toggle('has-error', !!msg);
  if (errEl) { errEl.textContent = msg; errEl.style.display = msg ? 'block' : 'none'; }
  return !msg;
}

function validateForm(formEl, rulesMap) {
  let valid = true;
  for (const [name, rules] of Object.entries(rulesMap)) {
    const el = formEl.querySelector(`[name="${name}"]`);
    if (el && !validateField(el, rules)) valid = false;
  }
  return valid;
}

function clearFormErrors(formEl) {
  formEl.querySelectorAll('.form-group').forEach(g => {
    g.classList.remove('has-error');
    const e = g.querySelector('.field-error');
    if (e) e.style.display = 'none';
  });
}

function showAlert(msg, type = 'info', containerId = 'alert-container') {
  const c = document.getElementById(containerId);
  if (!c) return;
  c.innerHTML = `<div class="alert alert-${type}">${msg}</div>`;
  setTimeout(() => { c.innerHTML = ''; }, 5000);
}
