-- V2__create_programs.sql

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
