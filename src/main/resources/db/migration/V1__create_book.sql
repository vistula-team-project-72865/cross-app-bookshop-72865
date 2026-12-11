CREATE TABLE book (
    id          BIGSERIAL PRIMARY KEY,
    title       VARCHAR(200)   NOT NULL,
    author      VARCHAR(120)   NOT NULL,
    description VARCHAR(1000),
    price       NUMERIC(10, 2) NOT NULL CHECK (price >= 0),
    stock       INTEGER        NOT NULL CHECK (stock >= 0),
    created_at  TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ    NOT NULL DEFAULT now()
);

CREATE INDEX idx_book_title ON book (lower(title));
