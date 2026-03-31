CREATE TABLE delivery_log
(
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    channel     VARCHAR(255) NOT NULL,
    status     VARCHAR(255) NOT NULL,
    attempt_number int NOT NULL,
    error_message TEXT,
    duration_ms BIGINT,
    created_at   TIMESTAMPTZ        DEFAULT NOW(),
    notification_id UUID NOT NULL REFERENCES notification(id)
);