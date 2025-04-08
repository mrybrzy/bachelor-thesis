-- Create user_budget_access table
CREATE TABLE user_budget_access
(
    user_budget_access_id SERIAL PRIMARY KEY,
    budget_id             INTEGER NOT NULL REFERENCES budget (budget_id),
    user_email            VARCHAR NOT NULL REFERENCES "user" (email),
    role                  VARCHAR NOT NULL CHECK (role IN ('viewer', 'editor'))
);

