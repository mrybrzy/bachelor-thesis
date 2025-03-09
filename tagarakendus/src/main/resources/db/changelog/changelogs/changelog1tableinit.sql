-- Create User table
CREATE TABLE "user"
(
    email         VARCHAR PRIMARY KEY,
    name          VARCHAR NOT NULL,
    password_hash VARCHAR NOT NULL,
    created_at    TIMESTAMP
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
VALUES ('Groceries', '#FF6347', '1f6d2'),
       ('Rent', '#8A2BE2', '1f3e0'),
       ('Utilities', '#FFD700', '1f6e0-fe0f'),
       ('Transportation', '#20B2AA', '1f697'),
       ('Entertainment', '#FF1493', '1f3a5'),
       ('Dining Out', '#FFA500', '1f37d-fe0f'),
       ('Insurance', '#228B22', '1f510'),
       ('Savings', '#00BFFF', '1f4b0'),
       ('Health & Fitness', '#FF4500', '1f3c3-200d-2642-fe0f'),
       ('Debt Payments', '#8B0000', '1f3e6'),
       ('Clothing', '#DC143C', '1f455'),
       ('Education', '#4682B4', '1f4da'),
       ('Subscriptions', '#6A5ACD', '1f4c5'),
       ('Gifts', '#FF6347', '1f381'),
       ('Pets', '#FFD700', '1f415'),
       ('Vacation', '#008080', '1f3d6-fe0f'),
       ('Charity', '#D2691E', '1f64c'),
       ('Investments', '#00FA9A', '1f4c8'),
       ('Business Expenses', '#8B4513', '1f4bc'),
       ('Taxes', '#B22222', '1f4b8'),
       ('Tech & Gadgets', '#FF4500', '1f9d1-200d-1f4bb'),
       ('Personal Care', '#D8BFD8', '1F485');


-- Create Budget table
CREATE TABLE budget
(
    budget_id   SERIAL PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    author      VARCHAR      NOT NULL REFERENCES "user" (email),
    category_id INTEGER      NOT NULL REFERENCES Category (category_id),
    estimate    FLOAT        NOT NULL,
    start_date  DATE         NOT NULL,
    end_date    DATE         NOT NULL,
    CONSTRAINT fk_budget_author FOREIGN KEY (author) REFERENCES "user" (email) ON DELETE CASCADE,
    CONSTRAINT fk_budget_category FOREIGN KEY (category_id) REFERENCES category (category_id) ON DELETE CASCADE
);



