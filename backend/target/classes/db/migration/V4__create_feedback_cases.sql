-- V4__create_feedback_cases.sql

CREATE TABLE beneficiaries (
    id           BIGSERIAL   PRIMARY KEY,
    full_name    VARCHAR(200) NOT NULL,
    phone        VARCHAR(50)  UNIQUE,
    email        VARCHAR(150) UNIQUE,
    date_of_birth DATE,
    gender       VARCHAR(10),
    address      VARCHAR(300),
    national_id  VARCHAR(50)  UNIQUE,
    tracking_id  VARCHAR(20)  NOT NULL UNIQUE,
    created_at   TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE feedback_cases (
    id              BIGSERIAL   PRIMARY KEY,
    case_number     VARCHAR(20) NOT NULL UNIQUE,
    beneficiary_id  BIGINT      NOT NULL REFERENCES beneficiaries(id),
    program_id      BIGINT      REFERENCES programs(id) ON DELETE SET NULL,
    service_id      BIGINT      REFERENCES services(id) ON DELETE SET NULL,
    case_type       VARCHAR(20) NOT NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'SUBMITTED',
    priority_level  VARCHAR(10) NOT NULL DEFAULT 'MEDIUM',
    subject         VARCHAR(200) NOT NULL,
    description     TEXT         NOT NULL,
    is_anonymous    BOOLEAN      NOT NULL DEFAULT FALSE,
    submitted_at    TIMESTAMP    NOT NULL DEFAULT NOW(),
    resolved_at     TIMESTAMP,
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE attachments (
    id           BIGSERIAL    PRIMARY KEY,
    case_id      BIGINT       NOT NULL REFERENCES feedback_cases(id) ON DELETE CASCADE,
    file_name    VARCHAR(255) NOT NULL,
    file_type    VARCHAR(100),
    file_size    BIGINT,
    storage_path VARCHAR(500) NOT NULL,
    uploaded_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);
