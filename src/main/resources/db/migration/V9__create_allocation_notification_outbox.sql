CREATE TABLE allocation_notification_outbox (

    notification_id UUID PRIMARY KEY,

    event_id UUID NOT NULL,

    order_reference VARCHAR(255) NOT NULL,

    channel VARCHAR(30) NOT NULL,

    idempotency_key VARCHAR(255) NOT NULL,

    payload TEXT NOT NULL,

    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',

    delivery_attempts INTEGER NOT NULL DEFAULT 0,

    created_at TIMESTAMPTZ NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    next_retry_at TIMESTAMPTZ NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    submitted_at TIMESTAMPTZ,

    provider_message_id VARCHAR(255),

    last_error TEXT,

    CONSTRAINT uk_notification_event_channel
        UNIQUE (event_id, channel),

    CONSTRAINT uk_notification_idempotency_key
        UNIQUE (idempotency_key),

    CONSTRAINT chk_notification_status
        CHECK (
            status IN (
                'PENDING',
                'SUBMITTED',
                'FAILED'
            )
        ),

    CONSTRAINT chk_notification_attempts
        CHECK (delivery_attempts >= 0)
);

CREATE INDEX idx_notification_outbox_pending
ON allocation_notification_outbox (
    next_retry_at,
    created_at,
    notification_id
)
WHERE status = 'PENDING';