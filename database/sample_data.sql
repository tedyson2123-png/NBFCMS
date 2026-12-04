-- ============================================================
--  NBF CMS  –  Sample / Seed Data
--  Run AFTER nbf_cms_schema.sql
-- ============================================================

-- -----------------------------------------------------------
--  USERS  (passwords are BCrypt of 'password123')
-- -----------------------------------------------------------
INSERT INTO users (username, password, email, full_name, role) VALUES
('admin',
 '$2a$10$7QJ8qSjMZ1Wz6NkFzKbKEOVW2ydJk/1nT5tL9RfI1xWaT3HmQBpUe',
 'admin@nbfcms.org', 'System Administrator', 'ADMIN'),

('manager1',
 '$2a$10$7QJ8qSjMZ1Wz6NkFzKbKEOVW2ydJk/1nT5tL9RfI1xWaT3HmQBpUe',
 'manager1@nbfcms.org', 'Alice Mwangi', 'PROGRAM_MANAGER'),

('casemanager1',
 '$2a$10$7QJ8qSjMZ1Wz6NkFzKbKEOVW2ydJk/1nT5tL9RfI1xWaT3HmQBpUe',
 'casemanager1@nbfcms.org', 'Brian Otieno', 'CASE_MANAGER'),

('officer1',
 '$2a$10$7QJ8qSjMZ1Wz6NkFzKbKEOVW2ydJk/1nT5tL9RfI1xWaT3HmQBpUe',
 'officer1@nbfcms.org', 'Carol Njeri', 'FIELD_OFFICER'),

('officer2',
 '$2a$10$7QJ8qSjMZ1Wz6NkFzKbKEOVW2ydJk/1nT5tL9RfI1xWaT3HmQBpUe',
 'officer2@nbfcms.org', 'David Kamau', 'FIELD_OFFICER');

-- -----------------------------------------------------------
--  PROGRAMS
-- -----------------------------------------------------------
INSERT INTO programs (name, description, start_date, end_date, active, manager_id) VALUES
('Food Security Program',
 'Provides food assistance and nutritional support to vulnerable households.',
 '2024-01-01', '2026-12-31', TRUE,
 (SELECT id FROM users WHERE username = 'manager1')),

('Clean Water Initiative',
 'Improves access to clean and safe drinking water in rural areas.',
 '2024-03-01', '2027-02-28', TRUE,
 (SELECT id FROM users WHERE username = 'manager1')),

('Education Support Program',
 'Scholarships and learning materials for underprivileged children.',
 '2023-09-01', '2026-08-31', TRUE,
 (SELECT id FROM users WHERE username = 'manager1'));

-- -----------------------------------------------------------
--  SERVICES
-- -----------------------------------------------------------
INSERT INTO services (name, description, program_id, active) VALUES
('Food Basket Distribution',
 'Monthly food basket delivery to enrolled households.',
 (SELECT id FROM programs WHERE name = 'Food Security Program'), TRUE),

('Nutrition Counselling',
 'One-on-one nutrition guidance sessions.',
 (SELECT id FROM programs WHERE name = 'Food Security Program'), TRUE),

('Borehole Installation',
 'Drilling and equipping of community boreholes.',
 (SELECT id FROM programs WHERE name = 'Clean Water Initiative'), TRUE),

('Water Kiosk Management',
 'Operation and maintenance of community water kiosks.',
 (SELECT id FROM programs WHERE name = 'Clean Water Initiative'), TRUE),

('School Fees Assistance',
 'Direct payment of school fees for qualifying students.',
 (SELECT id FROM programs WHERE name = 'Education Support Program'), TRUE),

('Stationery & Books Supply',
 'Provision of exercise books, pens and textbooks.',
 (SELECT id FROM programs WHERE name = 'Education Support Program'), TRUE);

-- -----------------------------------------------------------
--  BENEFICIARIES
-- -----------------------------------------------------------
INSERT INTO beneficiaries (full_name, phone, email, gender, address, national_id, tracking_id) VALUES
('Jane Wambui',   '+254711000001', 'jane.wambui@example.com',   'Female', 'Nairobi, Kenya',  'KE1234567', 'TRK-100001'),
('Peter Ochieng', '+254711000002', 'peter.ochieng@example.com', 'Male',   'Kisumu, Kenya',   'KE2345678', 'TRK-100002'),
('Mary Akinyi',   '+254711000003', NULL,                         'Female', 'Mombasa, Kenya',  'KE3456789', 'TRK-100003'),
('Anonymous',      NULL,           NULL,                         NULL,     NULL,               NULL,        'TRK-100004');

-- -----------------------------------------------------------
--  FEEDBACK CASES
-- -----------------------------------------------------------
INSERT INTO feedback_cases
    (case_number, beneficiary_id, program_id, service_id,
     case_type, status, priority_level, subject, description, is_anonymous)
VALUES
('CASE-00001',
 (SELECT id FROM beneficiaries WHERE tracking_id = 'TRK-100001'),
 (SELECT id FROM programs WHERE name = 'Food Security Program'),
 (SELECT id FROM services WHERE name = 'Food Basket Distribution'),
 'COMPLAINT', 'SUBMITTED', 'HIGH',
 'Missing food items in monthly basket',
 'My October basket was delivered with only 4 of the 7 listed items. Rice and cooking oil were missing.',
 FALSE),

('CASE-00002',
 (SELECT id FROM beneficiaries WHERE tracking_id = 'TRK-100002'),
 (SELECT id FROM programs WHERE name = 'Clean Water Initiative'),
 (SELECT id FROM services WHERE name = 'Borehole Installation'),
 'INQUIRY', 'IN_PROGRESS', 'MEDIUM',
 'Borehole pump broken for 3 weeks',
 'The community borehole pump has been out of order since 5 November. We are walking 5 km for water.',
 FALSE),

('CASE-00003',
 (SELECT id FROM beneficiaries WHERE tracking_id = 'TRK-100003'),
 NULL, NULL,
 'FEEDBACK', 'RESOLVED', 'LOW',
 'Positive feedback on nutrition counselling',
 'The nutrition counsellor was very helpful and my child is gaining healthy weight. Thank you!',
 FALSE),

('CASE-00004',
 (SELECT id FROM beneficiaries WHERE tracking_id = 'TRK-100004'),
 (SELECT id FROM programs WHERE name = 'Education Support Program'),
 (SELECT id FROM services WHERE name = 'School Fees Assistance'),
 'APPEAL', 'SUBMITTED', 'CRITICAL',
 'School fees payment not received by school',
 'My child was sent home today because the school says fees have not been paid despite my registration.',
 TRUE);
