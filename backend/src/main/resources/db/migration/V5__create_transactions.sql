CREATE TABLE transactions (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id     BIGINT         NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    account_id  BIGINT         NOT NULL,
    category_id BIGINT         NOT NULL,
    amount      NUMERIC(19, 2) NOT NULL CHECK (amount > 0),
    txn_date    DATE           NOT NULL,
    note        VARCHAR(255),
    -- the account and category must belong to the same user as the transaction
    FOREIGN KEY (account_id, user_id) REFERENCES accounts (id, user_id),
    FOREIGN KEY (category_id, user_id) REFERENCES categories (id, user_id)
);

CREATE INDEX idx_transactions_user_date ON transactions (user_id, txn_date DESC, id DESC);
CREATE INDEX idx_transactions_account ON transactions (account_id);
CREATE INDEX idx_transactions_category ON transactions (category_id);
