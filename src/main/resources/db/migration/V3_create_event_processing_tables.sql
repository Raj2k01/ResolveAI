CREATE TABLE outbox_events
(
    id              UUID PRIMARY KEY,
    aggregate_type  VARCHAR(50)  NOT NULL,
    aggregate_id    VARCHAR(100) NOT NULL,
    event_type      VARCHAR(100) NOT NULL,
    topic_name      VARCHAR(150) NOT NULL,
    partition_key   VARCHAR(100) NOT NULL,
    event_payload   TEXT         NOT NULL,
    status          VARCHAR(30)  NOT NULL,
    retry_count     INTEGER      NOT NULL DEFAULT 0,
    last_error      TEXT,
    created_at      TIMESTAMP    NOT NULL,
    published_at    TIMESTAMP,
    next_attempt_at TIMESTAMP
);

CREATE INDEX idx_outbox_status_created
    ON outbox_events (status, created_at);

CREATE INDEX idx_outbox_aggregate
    ON outbox_events (
        aggregate_type,
        aggregate_id
    );

CREATE TABLE processed_events
(
    event_id      UUID PRIMARY KEY,
    consumer_name VARCHAR(150) NOT NULL,
    event_type    VARCHAR(100) NOT NULL,
    processed_at  TIMESTAMP    NOT NULL
);

CREATE TABLE dead_letter_events
(
    id             BIGSERIAL PRIMARY KEY,
    event_id       UUID,
    source_topic   VARCHAR(150) NOT NULL,
    event_type     VARCHAR(100),
    event_payload  TEXT         NOT NULL,
    failure_reason TEXT,
    received_at    TIMESTAMP    NOT NULL,
    resolved       BOOLEAN      NOT NULL DEFAULT FALSE
);

CREATE INDEX idx_dead_letter_status
    ON dead_letter_events (
        resolved,
        received_at
    );