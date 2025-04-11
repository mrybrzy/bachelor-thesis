-- Create Budget table
CREATE TABLE budget
(
    budget_id   SERIAL PRIMARY KEY,
    author_id   INTEGER NOT NULL,
    category_id INTEGER NOT NULL,
    budget_type VARCHAR(10) NOT NULL,
    estimate    DECIMAL(10, 2) NOT NULL,
    description VARCHAR(255),
    start_date  DATE NOT NULL,
    end_date    DATE NOT NULL,
    CONSTRAINT fk_budget_author FOREIGN KEY (author_id) REFERENCES "user" (user_id) ON DELETE CASCADE,
    CONSTRAINT fk_budget_category FOREIGN KEY (category_id) REFERENCES category (category_id) ON DELETE CASCADE,
    CONSTRAINT chk_budget_type CHECK (budget_type IN ('expense', 'saving')),
    CONSTRAINT chk_budget_dates CHECK (start_date <= end_date)
);