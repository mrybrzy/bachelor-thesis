-- Create user_budget_access table
CREATE TABLE user_budget_access
(
    user_budget_access_id SERIAL PRIMARY KEY,
    budget_id             INTEGER NOT NULL REFERENCES budget (budget_id),
    user_id               INTEGER NOT NULL REFERENCES "user" (user_id),
    role                  VARCHAR NOT NULL,
    CONSTRAINT chk_role CHECK (role IN ('viewer', 'editor'))
);

