-- Create User table
CREATE TABLE "user"
(
    email         VARCHAR PRIMARY KEY,
    name          VARCHAR NOT NULL,
    password_hash VARCHAR NOT NULL,
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create Category table
CREATE TABLE category
(
    category_id                  SERIAL PRIMARY KEY,
    name                         VARCHAR(255) NOT NULL,
    color                        VARCHAR(7),
    emoji_unicode_representation VARCHAR,
    author                       VARCHAR,
    CONSTRAINT fk_category_author FOREIGN KEY (author) REFERENCES "user" (email) ON DELETE CASCADE
);

INSERT INTO category (name, color, emoji_unicode_representation)
VALUES ('Groceries', '#FFA07A', '1f6d2'),
       ('Rent', '#D8BFD8', '1f3e0'),
       ('Utilities', '#FFFACD', '1f6e0-fe0f'),
       ('Transportation', '#AFEEEE', '1f697'),
       ('Entertainment', '#FFB6C1', '1f3a5'),
       ('Dining Out', '#FFDAB9', '1f37d-fe0f'),
       ('Insurance', '#90EE90', '1f510'),
       ('Savings', '#87CEFA', '1f4b0'),
       ('Health & Fitness', '#FFA07A', '1f3c3-200d-2642-fe0f'),
       ('Debt Payments', '#CD5C5C', '1f3e6'),
       ('Clothing', '#FFB6C1', '1f455'),
       ('Education', '#B0C4DE', '1f4da'),
       ('Subscriptions', '#C6C3ED', '1f4c5'),
       ('Gifts', '#FFA07A', '1f381'),
       ('Pets', '#FFFACD', '1f415'),
       ('Vacation', '#20B2AA', '1f3d6-fe0f'),
       ('Charity', '#DEB887', '1f64c'),
       ('Investments', '#98FB98', '1f4c8'),
       ('Business Expenses', '#D2B48C', '1f4bc'),
       ('Taxes', '#FA8072', '1f4b8'),
       ('Tech & Gadgets', '#FFA07A', '1f9d1-200d-1f4bb'),
       ('Personal Care', '#E6E6FA', '1F485');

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

-- Create Expense table
CREATE TABLE expense
(
    expense_id  SERIAL PRIMARY KEY,
    user_email  VARCHAR        NOT NULL REFERENCES "user" (email),
    budget_id   INTEGER        NOT NULL REFERENCES budget (budget_id),
    amount      DECIMAL(10, 2) NOT NULL,
    description VARCHAR(255),
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);



