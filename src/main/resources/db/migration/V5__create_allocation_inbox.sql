CREATE TABLE allocation_inbox (

    consumer_name VARCHAR(100) NOT NULL,

    event_id UUID NOT NULL,

    processed_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_allocation_inbox
        PRIMARY KEY (consumer_name, event_id)
);