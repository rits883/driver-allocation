ALTER TABLE allocation_notification_outbox
ADD COLUMN cycle_attempts INTEGER NOT NULL DEFAULT 0,
ADD COLUMN manual_retry_count INTEGER NOT NULL DEFAULT 0,
ADD COLUMN last_failure_type VARCHAR(30);

UPDATE allocation_notification_outbox
SET cycle_attempts = delivery_attempts;

ALTER TABLE allocation_notification_outbox
ADD CONSTRAINT chk_notification_cycle_attempts
CHECK (
    cycle_attempts >= 0
    AND cycle_attempts <= delivery_attempts
);

ALTER TABLE allocation_notification_outbox
ADD CONSTRAINT chk_notification_manual_retry_count
CHECK (manual_retry_count >= 0);

ALTER TABLE allocation_notification_outbox
ADD CONSTRAINT chk_notification_failure_type
CHECK (
    last_failure_type IN (
        'RETRIABLE',
        'NON_RETRIABLE',
        'UNCERTAIN',
        'UNKNOWN'
    )
);


CREATE TABLE allocation_notification_retry_history (

    retry_id UUID PRIMARY KEY,

    notification_id UUID NOT NULL,

    requested_by VARCHAR(100) NOT NULL,

    reason TEXT NOT NULL,

    requested_at TIMESTAMPTZ NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    previous_delivery_attempts INTEGER NOT NULL,

    previous_cycle_attempts INTEGER NOT NULL,

    previous_failure_type VARCHAR(30),

    previous_error TEXT,

    CONSTRAINT fk_notification_retry_history
        FOREIGN KEY (notification_id)
        REFERENCES allocation_notification_outbox(
            notification_id
        )
);

CREATE INDEX idx_notification_retry_history
ON allocation_notification_retry_history (
    notification_id,
    requested_at
);