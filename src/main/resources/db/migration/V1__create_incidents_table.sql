CREATE TABLE incidents
(
    id                 BIGSERIAL PRIMARY KEY,
    incident_number    VARCHAR(30)   NOT NULL UNIQUE,
    title              VARCHAR(150)  NOT NULL,
    description        TEXT          NOT NULL,
    category           VARCHAR(30)   NOT NULL,
    priority           VARCHAR(20)   NOT NULL,
    status             VARCHAR(40)   NOT NULL,
    reporter_email     VARCHAR(150)  NOT NULL,
    assigned_team      VARCHAR(100),
    resolution_summary TEXT,
    created_at         TIMESTAMP     NOT NULL,
    updated_at         TIMESTAMP     NOT NULL,
    resolved_at        TIMESTAMP
);

CREATE INDEX idx_incident_number
    ON incidents (incident_number);

CREATE INDEX idx_incident_status
    ON incidents (status);

CREATE INDEX idx_incident_priority
    ON incidents (priority);

CREATE INDEX idx_incident_created_at
    ON incidents (created_at);