ALTER TABLE allocation_dlt_recovery
ADD COLUMN next_retry_at TIMESTAMPTZ
NOT NULL DEFAULT CURRENT_TIMESTAMP;

DROP INDEX idx_dlt_recovery_pending;

CREATE INDEX idx_dlt_recovery_pending
ON allocation_dlt_recovery (
    next_retry_at,
    requested_at,
    recovery_id
)
WHERE status = 'PENDING';