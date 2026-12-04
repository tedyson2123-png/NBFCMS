// feedback.js  –  public feedback submission form
document.addEventListener('DOMContentLoaded', async () => {
  const form      = document.getElementById('feedback-form');
  const programEl = document.getElementById('program-id');
  const serviceEl = document.getElementById('service-id');
  const anonEl    = document.getElementById('anonymous');
  const benefDiv  = document.getElementById('beneficiary-fields');
  if (!form) return;

  // Load active programs into dropdown
  try {
    const programs = await api.getActivePrograms();
    programs.forEach(p => {
      programEl.insertAdjacentHTML('beforeend',
        `<option value="${p.id}">${p.name}</option>`);
    });
  } catch {}

  // Load services when program changes
  programEl.addEventListener('change', async () => {
    serviceEl.innerHTML = '<option value="">-- Select Service (optional) --</option>';
    if (!programEl.value) return;
    try {
      const services = await api.getServices(programEl.value);
      services.forEach(s => {
        serviceEl.insertAdjacentHTML('beforeend',
          `<option value="${s.id}">${s.name}</option>`);
      });
    } catch {}
  });

  // Toggle beneficiary fields for anonymous
  anonEl && anonEl.addEventListener('change', () => {
    if (benefDiv) benefDiv.style.display = anonEl.checked ? 'none' : '';
  });

  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    clearFormErrors(form);

    const rules = {
      caseType:    { required: true },
      subject:     { required: true, minLength: 5, maxLength: 200 },
      description: { required: true, minLength: 20 }
    };
    if (!anonEl || !anonEl.checked) {
      rules.beneficiaryFullName = { required: true };
    }
    if (!validateForm(form, rules)) return;

    const btn = form.querySelector('[type=submit]');
    btn.disabled = true;
    btn.textContent = 'Submitting…';

    const payload = {
      caseType:              form.caseType.value,
      priorityLevel:         form.priorityLevel ? form.priorityLevel.value : 'MEDIUM',
      subject:               form.subject.value.trim(),
      description:           form.description.value.trim(),
      programId:             programEl.value || null,
      serviceId:             serviceEl.value || null,
      anonymous:             anonEl ? anonEl.checked : false,
      beneficiaryFullName:   form.beneficiaryFullName ? form.beneficiaryFullName.value.trim() : null,
      beneficiaryPhone:      form.beneficiaryPhone    ? form.beneficiaryPhone.value.trim()    : null,
      beneficiaryEmail:      form.beneficiaryEmail    ? form.beneficiaryEmail.value.trim()    : null,
      beneficiaryNationalId: form.beneficiaryNationalId ? form.beneficiaryNationalId.value.trim() : null,
    };

    try {
      const res = await api.submitCase(payload);
      document.getElementById('success-box').classList.remove('hidden');
      document.getElementById('result-case-number').textContent  = res.caseNumber;
      document.getElementById('result-tracking-id').textContent  = res.trackingId;
      form.closest('.form-wrap') && form.closest('.form-wrap').classList.add('hidden');
    } catch (err) {
      showAlert(err.message || 'Submission failed. Please try again.', 'error');
    } finally {
      btn.disabled = false;
      btn.textContent = 'Submit';
    }
  });
});
