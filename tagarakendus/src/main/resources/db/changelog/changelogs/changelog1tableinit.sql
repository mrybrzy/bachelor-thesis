-- Create User table
CREATE TABLE "user"
(
    user_id       SERIAL PRIMARY KEY,
    name          VARCHAR NOT NULL,
    email         VARCHAR NOT NULL UNIQUE,
    password_hash VARCHAR NOT NULL,
    created_at    TIMESTAMP
);

INSERT INTO "user" (name, email, password_hash, created_at)
VALUES
    ( 'Alice Johnson', 'alice@example.com', 'pass', NOW()),
    ('Bob Smith', 'bob@example.com', 'pass1', NOW()),
    ( 'Charlie Brown', 'charlie@example.com', 'pass2', NOW());

