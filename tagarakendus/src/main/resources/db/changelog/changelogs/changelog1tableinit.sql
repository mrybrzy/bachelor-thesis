-- Create User table
CREATE TABLE "user"
(
    user_id       SERIAL PRIMARY KEY,
    username      VARCHAR NOT NULL UNIQUE,
    name          VARCHAR NOT NULL,
    email         VARCHAR NOT NULL,
    password_hash VARCHAR NOT NULL,
    created_at    TIMESTAMP
);

INSERT INTO "user" (username, name, email, password_hash, created_at)
VALUES
    ('alice123', 'Alice Johnson', 'alice@example.com', '$2y$12$hash1', NOW()),
    ('bob456', 'Bob Smith', 'bob@example.com', '$2y$12$hash2', NOW()),
    ('charlie789', 'Charlie Brown', 'charlie@example.com', '$2y$12$hash3', NOW());

