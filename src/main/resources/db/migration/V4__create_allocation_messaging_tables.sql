CREATE TABLE allocation_outbox (
    event_id UUID PRIMARY KEY,

    order_reference VARCHAR(100) NOT NULL UNIQUE
        REFERENCES orders(order_reference),

    payload TEXT NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    published_at TIMESTAMPTZ
);

CREATE INDEX idx_allocation_outbox_pending
ON allocation_outbox (created_at, event_id)
WHERE published_at IS NULL;