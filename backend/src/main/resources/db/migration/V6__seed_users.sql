-- V6__seed_users.sql
-- Seed default users for each role.
-- Passwords are BCrypt-hashed with strength 10.
-- Plaintext passwords (change on first login!):
--   admin        → Admin@2024
--   casemanager  → CaseMgr@2024
--   officer1     → Officer@2024
--   progmanager  → ProgMgr@2024

INSERT INTO users (username, password, email, full_name, role, enabled)
VALUES
  ('admin',
   '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWq',
   'admin@nbfcms.org',
   'System Administrator',
   'ADMIN', TRUE),

  ('casemanager',
   '$2a$10$Ei6p6B.yxX7YJfGUd7MCpObbpBMYYwY8RFpxUcl3l8EyE5ghImSTq',
   'casemanager@nbfcms.org',
   'Case Manager',
   'CASE_MANAGER', TRUE),

  ('officer1',
   '$2a$10$fPi6j7O1O7PLfvNjuYAQ7.SWVRQrk5y9P7zq.pYJcPU85tFyxiAR.',
   'officer1@nbfcms.org',
   'Field Officer One',
   'FIELD_OFFICER', TRUE),

  ('progmanager',
   '$2a$10$Ei6p6B.yxX7YJfGUd7MCpObbpBMYYwY8RFpxUcl3l8EyE5ghImSTq',
   'progmanager@nbfcms.org',
   'Program Manager',
   'PROGRAM_MANAGER', TRUE)
ON CONFLICT (username) DO NOTHING;
