-- Create Budget table
CREATE TABLE budget
(
    budget_id   SERIAL PRIMARY KEY,
    name        VARCHAR(255)   NOT NULL,
    author      VARCHAR        NOT NULL REFERENCES "user" (email),
    category_id INTEGER        NOT NULL REFERENCES Category (category_id),
    estimate    DECIMAL(10, 2) NOT NULL,
    start_date  DATE           NOT NULL,
    end_date    DATE           NOT NULL,
    CONSTRAINT fk_budget_author FOREIGN KEY (author) REFERENCES "user" (email) ON DELETE CASCADE,
    CONSTRAINT fk_budget_category FOREIGN KEY (category_id) REFERENCES category (category_id) ON DELETE CASCADE
);