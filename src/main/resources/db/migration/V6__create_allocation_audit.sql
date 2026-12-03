CREATE TABLE allocation_audit (

    id BIGSERIAL PRIMARY KEY,

    event_id UUID NOT NULL UNIQUE,

    order_reference VARCHAR(100) NOT NULL,

    event_type VARCHAR(40) NOT NULL,

    payload TEXT NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_allocation_audit_order
ON allocation_audit (order_reference);