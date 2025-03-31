-- Create Budget table
CREATE TABLE budget
(
    budget_id   SERIAL PRIMARY KEY,
    author      VARCHAR        NOT NULL REFERENCES "user" (email),
    category_id INTEGER        NOT NULL REFERENCES category (category_id),
    budget_type VARCHAR(10)    NOT NULL CHECK (budget_type IN ('expense', 'saving')),
    estimate    DECIMAL(10, 2) NOT NULL,
    description VARCHAR(255),
    start_date  DATE           NOT NULL,
    end_date    DATE           NOT NULL,
    CONSTRAINT fk_budget_author FOREIGN KEY (author) REFERENCES "user" (email) ON DELETE CASCADE,
    CONSTRAINT fk_budget_category FOREIGN KEY (category_id) REFERENCES category (category_id) ON DELETE CASCADE,
    CONSTRAINT chk_budget_dates CHECK (start_date <= end_date)

);