-- V1__create_users.sql

CREATE TABLE users (
    id         BIGSERIAL    PRIMARY KEY,
    username   VARCHAR(100) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    email      VARCHAR(150) NOT NULL UNIQUE,
    full_name  VARCHAR(200) NOT NULL,
    role       VARCHAR(30)  NOT NULL,
    enabled    BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- Default admin user (password = 'admin123' BCrypt-hashed)
INSERT INTO users (username, password, email, full_name, role)
VALUES ('admin',
        '$2a$10$7QJ8qSjMZ1Wz6NkFzKbKEOVW2ydJk/1nT5tL9RfI1xWaT3HmQBpUe',
        'admin@nbfcms.org',
        'System Administrator',
        'ADMIN');
