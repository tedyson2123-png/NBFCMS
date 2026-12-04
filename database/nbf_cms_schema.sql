-- ============================================================
--  NBF CMS  –  Full Database Schema  (PostgreSQL)
-- ============================================================

-- Drop in reverse-dependency order (safe for re-runs)
DROP TABLE IF EXISTS referrals          CASCADE;
DROP TABLE IF EXISTS resolutions        CASCADE;
DROP TABLE IF EXISTS case_audit_logs    CASCADE;
DROP TABLE IF EXISTS case_responses     CASCADE;
DROP TABLE IF EXISTS case_assignments   CASCADE;
DROP TABLE IF EXISTS attachments        CASCADE;
DROP TABLE IF EXISTS feedback_cases     CASCADE;
DROP TABLE IF EXISTS beneficiaries      CASCADE;
DROP TABLE IF EXISTS services           CASCADE;
DROP TABLE IF EXISTS programs           CASCADE;
DROP TABLE IF EXISTS users              CASCADE;

-- -----------------------------------------------------------
--  USERS
-- -----------------------------------------------------------
CREATE TABLE users (
    id         BIGSERIAL    PRIMARY KEY,
    username   VARCHAR(100) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    email      VARCHAR(150) NOT NULL UNIQUE,
    full_name  VARCHAR(200) NOT NULL,
    role       VARCHAR(30)  NOT NULL
                   CHECK (role IN ('ADMIN','CASE_MANAGER','FIELD_OFFICER','PROGRAM_MANAGER')),
    enabled    BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- -----------------------------------------------------------
--  PROGRAMS
-- -----------------------------------------------------------
CREATE TABLE programs (
    id          BIGSERIAL    PRIMARY KEY,
    name        VARCHAR(150) NOT NULL UNIQUE,
    description VARCHAR(1000),
    start_date  DATE,
    end_date    DATE,
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    manager_id  BIGINT       REFERENCES users(id) ON DELETE SET NULL,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- -----------------------------------------------------------
--  SERVICES  (sub-components of a program)
-- -----------------------------------------------------------
CREATE TABLE services (
    id          BIGSERIAL    PRIMARY KEY,
    name        VARCHAR(150) NOT NULL,
    description VARCHAR(500),
    program_id  BIGINT       NOT NULL REFERENCES programs(id) ON DELETE CASCADE,
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- -----------------------------------------------------------
--  BENEFICIARIES
-- -----------------------------------------------------------
CREATE TABLE beneficiaries (
    id            BIGSERIAL    PRIMARY KEY,
    full_name     VARCHAR(200) NOT NULL,
    phone         VARCHAR(50)  UNIQUE,
    email         VARCHAR(150) UNIQUE,
    date_of_birth DATE,
    gender        VARCHAR(10),
    address       VARCHAR(300),
    national_id   VARCHAR(50)  UNIQUE,
    tracking_id   VARCHAR(20)  NOT NULL UNIQUE,
    created_at    TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- -----------------------------------------------------------
--  FEEDBACK CASES
-- -----------------------------------------------------------
CREATE TABLE feedback_cases (
    id             BIGSERIAL    PRIMARY KEY,
    case_number    VARCHAR(20)  NOT NULL UNIQUE,
    beneficiary_id BIGINT       NOT NULL REFERENCES beneficiaries(id),
    program_id     BIGINT       REFERENCES programs(id)  ON DELETE SET NULL,
    service_id     BIGINT       REFERENCES services(id)  ON DELETE SET NULL,
    case_type      VARCHAR(20)  NOT NULL
                       CHECK (case_type IN ('COMPLAINT','FEEDBACK','INQUIRY','SUGGESTION','APPEAL')),
    status         VARCHAR(20)  NOT NULL DEFAULT 'SUBMITTED'
                       CHECK (status IN ('SUBMITTED','UNDER_REVIEW','ASSIGNED','IN_PROGRESS',
                                         'RESOLVED','CLOSED','REJECTED')),
    priority_level VARCHAR(10)  NOT NULL DEFAULT 'MEDIUM'
                       CHECK (priority_level IN ('LOW','MEDIUM','HIGH','CRITICAL')),
    subject        VARCHAR(200) NOT NULL,
    description    TEXT         NOT NULL,
    is_anonymous   BOOLEAN      NOT NULL DEFAULT FALSE,
    submitted_at   TIMESTAMP    NOT NULL DEFAULT NOW(),
    resolved_at    TIMESTAMP,
    updated_at     TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- -----------------------------------------------------------
--  ATTACHMENTS
-- -----------------------------------------------------------
CREATE TABLE attachments (
    id           BIGSERIAL    PRIMARY KEY,
    case_id      BIGINT       NOT NULL REFERENCES feedback_cases(id) ON DELETE CASCADE,
    file_name    VARCHAR(255) NOT NULL,
    file_type    VARCHAR(100),
    file_size    BIGINT,
    storage_path VARCHAR(500) NOT NULL,
    uploaded_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- -----------------------------------------------------------
--  CASE ASSIGNMENTS
-- -----------------------------------------------------------
CREATE TABLE case_assignments (
    id             BIGSERIAL PRIMARY KEY,
    case_id        BIGINT    NOT NULL REFERENCES feedback_cases(id) ON DELETE CASCADE,
    assigned_to_id BIGINT    NOT NULL REFERENCES users(id),
    assigned_by_id BIGINT    NOT NULL REFERENCES users(id),
    notes          VARCHAR(500),
    is_active      BOOLEAN   NOT NULL DEFAULT TRUE,
    assigned_at    TIMESTAMP NOT NULL DEFAULT NOW()
);

-- -----------------------------------------------------------
--  CASE RESPONSES
-- -----------------------------------------------------------
CREATE TABLE case_responses (
    id           BIGSERIAL PRIMARY KEY,
    case_id      BIGINT    NOT NULL REFERENCES feedback_cases(id) ON DELETE CASCADE,
    responder_id BIGINT    NOT NULL REFERENCES users(id),
    message      TEXT      NOT NULL,
    is_internal  BOOLEAN   NOT NULL DEFAULT FALSE,
    responded_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- -----------------------------------------------------------
--  CASE AUDIT LOGS
-- -----------------------------------------------------------
CREATE TABLE case_audit_logs (
    id            BIGSERIAL    PRIMARY KEY,
    case_id       BIGINT       NOT NULL REFERENCES feedback_cases(id) ON DELETE CASCADE,
    changed_by_id BIGINT       REFERENCES users(id) ON DELETE SET NULL,
    action        VARCHAR(100) NOT NULL,
    field_changed VARCHAR(100),
    old_value     VARCHAR(500),
    new_value     VARCHAR(500),
    changed_at    TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- -----------------------------------------------------------
--  RESOLUTIONS
-- -----------------------------------------------------------
CREATE TABLE resolutions (
    id                    BIGSERIAL PRIMARY KEY,
    case_id               BIGINT    NOT NULL UNIQUE REFERENCES feedback_cases(id) ON DELETE CASCADE,
    resolved_by_id        BIGINT    NOT NULL REFERENCES users(id),
    summary               TEXT      NOT NULL,
    action_taken          TEXT,
    beneficiary_satisfied BOOLEAN,
    resolved_at           TIMESTAMP NOT NULL DEFAULT NOW()
);

-- -----------------------------------------------------------
--  REFERRALS
-- -----------------------------------------------------------
CREATE TABLE referrals (
    id                       BIGSERIAL    PRIMARY KEY,
    case_id                  BIGINT       NOT NULL REFERENCES feedback_cases(id) ON DELETE CASCADE,
    referred_by_id           BIGINT       NOT NULL REFERENCES users(id),
    referred_to_organization VARCHAR(200) NOT NULL,
    referred_to_contact      VARCHAR(150),
    reason                   VARCHAR(500),
    follow_up_required       BOOLEAN      NOT NULL DEFAULT FALSE,
    follow_up_notes          TEXT,
    referred_at              TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at               TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- -----------------------------------------------------------
--  INDEXES
-- -----------------------------------------------------------
CREATE INDEX idx_feedback_cases_status      ON feedback_cases(status);
CREATE INDEX idx_feedback_cases_type        ON feedback_cases(case_type);
CREATE INDEX idx_feedback_cases_beneficiary ON feedback_cases(beneficiary_id);
CREATE INDEX idx_case_assignments_officer   ON case_assignments(assigned_to_id);
CREATE INDEX idx_case_responses_case        ON case_responses(case_id);
CREATE INDEX idx_referrals_case             ON referrals(case_id);
