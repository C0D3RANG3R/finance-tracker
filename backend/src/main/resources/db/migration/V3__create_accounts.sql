CREATE TABLE accounts (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id         BIGINT        NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    name            VARCHAR(100)  NOT NULL,
    type            VARCHAR(20)   NOT NULL CHECK (type IN ('BANK', 'CASH', 'CREDIT_CARD', 'WALLET')),
    opening_balance NUMERIC(19, 2) NOT NULL,
    UNIQUE (user_id, name),
    -- lets transactions require that the account belongs to the same user
    UNIQUE (id, user_id)
);
