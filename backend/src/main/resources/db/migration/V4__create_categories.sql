CREATE TABLE categories (
    id      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id BIGINT       NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    name    VARCHAR(100) NOT NULL,
    kind    VARCHAR(10)  NOT NULL CHECK (kind IN ('INCOME', 'EXPENSE')),
    UNIQUE (user_id, name, kind),
    UNIQUE (id, user_id)
);
