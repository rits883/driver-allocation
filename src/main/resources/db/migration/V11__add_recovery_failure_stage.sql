ALTER TABLE allocation_dlt_recovery
ADD COLUMN failure_stage VARCHAR(40);

ALTER TABLE allocation_dlt_recovery
ADD CONSTRAINT chk_recovery_failure_stage
CHECK (
    failure_stage IN (
        'PUBLICATION',
        'CONSUMER_PROCESSING',
        'NOTIFICATION_SUBMISSION'
    )
);