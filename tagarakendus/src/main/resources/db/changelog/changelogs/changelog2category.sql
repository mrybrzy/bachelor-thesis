-- Create Category table
CREATE TABLE category
(
    category_id                  SERIAL PRIMARY KEY,
    name                         VARCHAR(255) NOT NULL,
    category_type                VARCHAR(10)  NOT NULL,
    color                        VARCHAR(7),
    emoji_unicode_representation VARCHAR,
    author_id                    INTEGER,
    CONSTRAINT fk_category_author FOREIGN KEY (author_id) REFERENCES "user" (user_id) ON DELETE CASCADE,
    CONSTRAINT chk_category_type CHECK (category.category_type IN ('expense', 'saving'))
);

INSERT INTO category (name, category_type, color, emoji_unicode_representation)
VALUES ('Groceries', 'expense', '#FFA07A', '1f6d2'),
       ('Rent', 'expense', '#D8BFD8', '1f3e0'),
       ('Utilities', 'expense', '#FFFACD', '1f6e0-fe0f'),
       ('Transportation', 'expense', '#AFEEEE', '1f697'),
       ('Entertainment', 'expense', '#FFB6C1', '1f3a5'),
       ('Dining Out', 'expense', '#FFDAB9', '1f37d-fe0f'),
       ('Insurance', 'expense', '#90EE90', '1f510'),
       ('Health & Fitness', 'expense', '#FFA07A', '1f3c3-200d-2642-fe0f'),
       ('Clothing', 'expense', '#FFB6C1', '1f455'),
       ('Education', 'expense', '#B0C4DE', '1f4da'),
       ('Subscriptions', 'expense', '#C6C3ED', '1f4c5'),
       ('Gifts', 'expense', '#FFA07A', '1f381'),
       ('Pets', 'expense', '#FFFACD', '1f415'),
       ('Vacation', 'expense', '#20B2AA', '1f3d6-fe0f'),
       ('Charity', 'expense', '#DEB887', '1f64c'),
       ('Business Expenses', 'expense', '#D2B48C', '1f4bc'),
       ('Taxes', 'expense', '#FA8072', '1f4b8'),
       ('Tech & Gadgets', 'expense', '#FFA07A', '1f9d1-200d-1f4bb'),
       ('Personal Care', 'expense', '#E6E6FA', '1F485');


INSERT INTO category (name, category_type, color, emoji_unicode_representation)
VALUES ('Emergency Fund', 'saving', '#ADD8E6', '1f6a8'),
       ('Retirement Savings', 'saving', '#98FB98', '1f9d1-200d-1f3eb'),
       ('Investments', 'saving', '#32CD32', '1f4c8'),
       ('Stock Purchases', 'saving', '#66CDAA', '1f4b2'),
       ('Real Estate Fund', 'saving', '#F4A460', '1f3e1'),
       ('Vacation Fund', 'saving', '#20B2AA', '1f3d6-fe0f'),
       ('Education Fund', 'saving', '#B0C4DE', '1f393'),
       ('Home Down Payment', 'saving', '#DEB887', '1f3e0'),
       ('Car Purchase Fund', 'saving', '#B0E0E6', '1f697'),
       ('Wedding Savings', 'saving', '#FFC0CB', '1f492'),
       ('Debt Payments', 'saving', '#CD5C5C', '1f3e6'),
       ('Savings', 'saving', '#87CEFA', '1f4b0');