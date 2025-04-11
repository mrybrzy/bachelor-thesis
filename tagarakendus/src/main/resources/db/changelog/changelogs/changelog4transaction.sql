-- Create Expense table
CREATE TABLE transaction
(
    transaction_id  SERIAL PRIMARY KEY,
    user_email  VARCHAR        NOT NULL REFERENCES "user" (email),
    budget_id   INTEGER        NOT NULL REFERENCES budget (budget_id),
    amount      DECIMAL(10, 2) NOT NULL,
    description VARCHAR(255),
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);