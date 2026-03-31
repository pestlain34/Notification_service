CREATE TABLE notification
(
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_id     VARCHAR(255) NOT NULL UNIQUE,
    channel     VARCHAR(255) NOT NULL,
    recipient   VARCHAR(255) NOT NULL,
    subject     VARCHAR(255),
    body        TEXT NOT NULL,
    priority    VARCHAR(255) NOT NULL,
    status      VARCHAR(255) NOT NULL,
    retry_count  int          NOT NULL,
    max_retries  int          NOT NULL,
    next_retry_at TIMESTAMPTZ,
    created_at   TIMESTAMPTZ        DEFAULT NOW(),
    updated_at   TIMESTAMPTZ
);