CREATE TABLE incidents (
    id BIGSERIAL PRIMARY KEY,

    monitoring_id BIGINT NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',

    started_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    resolved_at TIMESTAMP,

    failure_message TEXT,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_incidents_monitoring
        FOREIGN KEY (monitoring_id)
        REFERENCES monitorings(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_incidents_status
        CHECK (status IN ('OPEN', 'RESOLVED'))
);

CREATE INDEX idx_incidents_monitoring
    ON incidents(monitoring_id);

CREATE INDEX idx_incidents_status
    ON incidents(status);

-- Prevent multiple OPEN incidents for the same monitoring.
CREATE UNIQUE INDEX uk_incidents_open_monitoring
    ON incidents(monitoring_id)
    WHERE status = 'OPEN';