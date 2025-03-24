-- Create User table
CREATE TABLE "user"
(
    email         VARCHAR PRIMARY KEY,
    name          VARCHAR NOT NULL,
    password_hash VARCHAR NOT NULL,
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
