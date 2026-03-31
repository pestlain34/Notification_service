CREATE TABLE notification_template
(
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name    VARCHAR(255) NOT NULL UNIQUE,
    channel     VARCHAR(255) NOT NULL,
    subject_template   VARCHAR(255),
    body_template        TEXT NOT NULL,
    active    BOOLEAN  NOT NULL,
    created_at   TIMESTAMPTZ        DEFAULT NOW(),
    updated_at   TIMESTAMPTZ
);