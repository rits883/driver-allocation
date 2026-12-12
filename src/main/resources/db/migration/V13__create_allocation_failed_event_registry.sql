CREATE TABLE allocation_failed_event_registry (

    failed_event_id UUID PRIMARY KEY,

    event_id UUID,

    consumer_name VARCHAR(100) NOT NULL,

    order_reference VARCHAR(255),

    dlt_topic VARCHAR(249) NOT NULL,

    dlt_partition INTEGER NOT NULL,

    dlt_offset BIGINT NOT NULL,

    original_topic VARCHAR(249),

    original_partition INTEGER,

    original_offset BIGINT,

    source_recovery_id UUID,

    exception_class VARCHAR(512),

    exception_message TEXT,

    payload_valid BOOLEAN NOT NULL,

    detected_at TIMESTAMPTZ NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uk_failed_event_dlt_record
        UNIQUE (
            dlt_topic,
            dlt_partition,
            dlt_offset
        ),

    CONSTRAINT chk_failed_event_partition
        CHECK (dlt_partition >= 0),

    CONSTRAINT chk_failed_event_offset
        CHECK (dlt_offset >= 0)
);

CREATE INDEX idx_failed_event_event_id
ON allocation_failed_event_registry(event_id);

CREATE INDEX idx_failed_event_order_reference
ON allocation_failed_event_registry(order_reference);

CREATE INDEX idx_failed_event_detected_at
ON allocation_failed_event_registry(
    detected_at DESC,
    failed_event_id
);