ALTER TABLE allocation_dlt_recovery
ADD COLUMN notification_id UUID;

ALTER TABLE allocation_dlt_recovery
ADD CONSTRAINT fk_dlt_recovery_notification
FOREIGN KEY (notification_id)
REFERENCES allocation_notification_outbox(notification_id);

CREATE INDEX idx_dlt_recovery_notification
ON allocation_dlt_recovery(notification_id)
WHERE notification_id IS NOT NULL;