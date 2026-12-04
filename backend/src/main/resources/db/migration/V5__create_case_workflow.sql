-- V5__create_case_workflow.sql

CREATE TABLE case_assignments (
    id              BIGSERIAL PRIMARY KEY,
    case_id         BIGINT    NOT NULL REFERENCES feedback_cases(id) ON DELETE CASCADE,
    assigned_to_id  BIGINT    NOT NULL REFERENCES users(id),
    assigned_by_id  BIGINT    NOT NULL REFERENCES users(id),
    notes           VARCHAR(500),
    is_active       BOOLEAN   NOT NULL DEFAULT TRUE,
    assigned_at     TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE case_responses (
    id           BIGSERIAL PRIMARY KEY,
    case_id      BIGINT    NOT NULL REFERENCES feedback_cases(id) ON DELETE CASCADE,
    responder_id BIGINT    NOT NULL REFERENCES users(id),
    message      TEXT      NOT NULL,
    is_internal  BOOLEAN   NOT NULL DEFAULT FALSE,
    responded_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE case_audit_logs (
    id              BIGSERIAL    PRIMARY KEY,
    case_id         BIGINT       NOT NULL REFERENCES feedback_cases(id) ON DELETE CASCADE,
    changed_by_id   BIGINT       REFERENCES users(id) ON DELETE SET NULL,
    action          VARCHAR(100) NOT NULL,
    field_changed   VARCHAR(100),
    old_value       VARCHAR(500),
    new_value       VARCHAR(500),
    changed_at      TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE resolutions (
    id                    BIGSERIAL PRIMARY KEY,
    case_id               BIGINT    NOT NULL UNIQUE REFERENCES feedback_cases(id) ON DELETE CASCADE,
    resolved_by_id        BIGINT    NOT NULL REFERENCES users(id),
    summary               TEXT      NOT NULL,
    action_taken          TEXT,
    beneficiary_satisfied BOOLEAN,
    resolved_at           TIMESTAMP NOT NULL DEFAULT NOW()
);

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
