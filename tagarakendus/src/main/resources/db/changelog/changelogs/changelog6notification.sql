-- Create notification table
CREATE TABLE notification
(
    notification_id SERIAL PRIMARY KEY,
    recipient_id    INTEGER     NOT NULL,
    budget_id       INTEGER     NOT NULL,
    action_user_id  INTEGER     NOT NULL,
    type            VARCHAR(50) NOT NULL,
    amount          DECIMAL(10, 2),
    user_id         INTEGER,
    is_read         BOOLEAN     NOT NULL DEFAULT false,
    created_at      TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notification_recipient FOREIGN KEY (recipient_id) REFERENCES "user" (user_id),
    CONSTRAINT fk_notification_budget FOREIGN KEY (budget_id) REFERENCES budget (budget_id),
    CONSTRAINT fk_notification_action_user FOREIGN KEY (action_user_id) REFERENCES "user" (user_id)
);

CREATE INDEX idx_notification_recipient_read ON notification (recipient_id, is_read);
