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
VALUES ('Groceries', '#FF6347', '\U0001F96D'),
       ('Rent', '#8A2BE2', '\U0001F3E0'),
       ('Utilities', '#FFD700', '\U0001F50C'),
       ('Transportation', '#20B2AA', '\U0001F68C'),
       ('Entertainment', '#FF1493', '\U0001F3AC'),
       ('Dining Out', '#FFA500', '\U0001F37D'),
       ('Insurance', '#228B22', '\U0001F4B8'),
       ('Savings', '#00BFFF', '\U0001F4B0'),
       ('Health & Fitness', '#FF4500', '\U0001F3CB'),
       ('Debt Payments', '#8B0000', '\U0001F4B4'),
       ('Clothing', '#DC143C', '\U0001F457'),
       ('Education', '#4682B4', '\U0001F393'),
       ('Home Improvements', '#32CD32', '\U0001F6CB'),
       ('Subscriptions', '#6A5ACD', '\U0001F4D6'),
       ('Miscellaneous', '#A52A2A', '\U0001F4A1'),
       ('Gifts', '#FF6347', '\U0001F381'),
       ('Pets', '#FFD700', '\U0001F431'),
       ('Vacation', '#008080', '\U0001F30D'),
       ('Charity', '#D2691E', '\U0001F64F'),
       ('Investments', '#00FA9A', '\U0001F4B8'),
       ('Business Expenses', '#8B4513', '\U0001F4C8'),
       ('Taxes', '#B22222', '\U0001F4C5'),
       ('Tech & Gadgets', '#FF4500', '\U0001F4BB'),
       ('Subscriptions', '#6A5ACD', '\U0001F4D6'),
       ('Lending/Borrowing', '#8B0000', '\U0001F4B0'),
       ('Personal Care', '#D8BFD8', '\U0001F485');


-- Create Budget table
CREATE TABLE budget
(
    budget_id   SERIAL PRIMARY KEY,
    author      INTEGER NOT NULL REFERENCES "user" (email),
    category_id INTEGER NOT NULL REFERENCES Category (category_id),
    estimate    FLOAT   NOT NULL,
    start_date  DATE    NOT NULL,
    end_date    DATE    NOT NULL,
    CONSTRAINT fk_budget_author FOREIGN KEY (author) REFERENCES "user" (email) ON DELETE CASCADE,
    CONSTRAINT fk_budget_category FOREIGN KEY (category_id) REFERENCES category (category_id) ON DELETE CASCADE
);



