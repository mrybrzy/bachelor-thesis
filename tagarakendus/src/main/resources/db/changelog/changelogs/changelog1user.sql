-- Create User table
CREATE TABLE "user"
(
    user_id       SERIAL PRIMARY KEY,
    email         VARCHAR(255) NOT NULL UNIQUE,
    name          VARCHAR(100) NOT NULL,
    password_hash VARCHAR      NOT NULL,
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
