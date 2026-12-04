-- V3__create_services.sql

CREATE TABLE services (
    id          BIGSERIAL    PRIMARY KEY,
    name        VARCHAR(150) NOT NULL,
    description VARCHAR(500),
    program_id  BIGINT       NOT NULL REFERENCES programs(id) ON DELETE CASCADE,
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);
