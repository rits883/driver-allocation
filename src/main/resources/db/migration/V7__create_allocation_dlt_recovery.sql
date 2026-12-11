CREATE TABLE allocation_dlt_recovery (

    recovery_id UUID PRIMARY KEY,

    event_id UUID NOT NULL,

    dlt_topic VARCHAR(249) NOT NULL,

    dlt_partition INTEGER NOT NULL
        CHECK (dlt_partition >= 0),

    dlt_offset BIGINT NOT NULL
        CHECK (dlt_offset >= 0),

    order_reference VARCHAR(100) NOT NULL,

    payload TEXT NOT NULL,

    status VARCHAR(30) NOT NULL
        DEFAULT 'PENDING',

    publication_attempts INTEGER NOT NULL
        DEFAULT 0,

    requested_by VARCHAR(100) NOT NULL,

    requested_at TIMESTAMPTZ NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    published_at TIMESTAMPTZ,

    recovered_at TIMESTAMPTZ,

    last_error TEXT,

    CONSTRAINT uk_dlt_recovery_record
        UNIQUE (dlt_topic, dlt_partition, dlt_offset),

    CONSTRAINT chk_recovery_status
        CHECK (
            status IN (
                'PENDING',
                'PUBLISHED',
                'RECOVERED',
                'FAILED'
            )
        )
);

CREATE INDEX idx_dlt_recovery_pending
ON allocation_dlt_recovery (requested_at, recovery_id)
WHERE status = 'PENDING';