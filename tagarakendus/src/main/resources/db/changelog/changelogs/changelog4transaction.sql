-- Create Expense table
CREATE TABLE transaction
(
    transaction_id SERIAL         PRIMARY KEY ,
    user_id        INTEGER        NOT NULL,
    budget_id      INTEGER        NOT NULL,
    amount         DECIMAL(10, 2) NOT NULL,
    description    VARCHAR(255),
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_transaction_user FOREIGN KEY (user_id) REFERENCES "user" (user_id) ON DELETE CASCADE,
    CONSTRAINT fk_transaction_budget FOREIGN KEY (budget_id) REFERENCES budget (budget_id) ON DELETE CASCADE
);
