CREATE TABLE monitoring_results (
    id BIGSERIAL PRIMARY KEY,
    monitoring_id BIGINT NOT NULL,
    status_code INTEGER,
    response_time BIGINT,
    success BOOLEAN NOT NULL,
    error_message TEXT,
    checked_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_monitoring_results_monitoring
        FOREIGN KEY (monitoring_id)
        REFERENCES monitorings(id)
        ON DELETE CASCADE
);

CREATE INDEX idx_monitoring_results_monitoring
    ON monitoring_results(monitoring_id);

CREATE INDEX idx_monitoring_results_checked_at
    ON monitoring_results(checked_at);