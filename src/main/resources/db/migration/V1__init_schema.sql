CREATE TABLE provider (
    id            BIGSERIAL    PRIMARY KEY,
    name          VARCHAR(255) NOT NULL UNIQUE,
    contact_email VARCHAR(255)
);

CREATE TABLE quote (
    id            BIGSERIAL                   PRIMARY KEY,
    coverage_type VARCHAR(255)                NOT NULL,
    price         NUMERIC(12, 2)              NOT NULL,
    provider_id   BIGINT                      NOT NULL REFERENCES provider (id),
    created_at    TIMESTAMP WITH TIME ZONE    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_quote_provider_id    ON quote (provider_id);
CREATE INDEX idx_quote_coverage_price ON quote (coverage_type, price ASC);
