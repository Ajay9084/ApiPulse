
CREATE TABLE alert_rules (
    id BIGSERIAL PRIMARY KEY,
    monitoring_id BIGINT NOT NULL UNIQUE,
    recipient VARCHAR(255) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    notify_on_recovery BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_alert_rules_monitoring
        FOREIGN KEY (monitoring_id)
        REFERENCES monitorings(id)
        ON DELETE CASCADE
);

CREATE INDEX idx_alert_rules_monitoring
    ON alert_rules(monitoring_id);

CREATE TABLE alert_events (
    id BIGSERIAL PRIMARY KEY,
    alert_rule_id BIGINT NOT NULL,
    incident_id BIGINT NOT NULL,
    event_type VARCHAR(30) NOT NULL,
    notification_id BIGINT UNIQUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_alert_events_rule
        FOREIGN KEY (alert_rule_id)
        REFERENCES alert_rules(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_alert_events_incident
        FOREIGN KEY (incident_id)
        REFERENCES incidents(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_alert_events_notification
        FOREIGN KEY (notification_id)
        REFERENCES notifications(id)
        ON DELETE SET NULL,

    CONSTRAINT chk_alert_event_type
        CHECK (event_type IN ('INCIDENT_OPENED', 'INCIDENT_RESOLVED')),

    CONSTRAINT uk_alert_event
        UNIQUE (alert_rule_id, incident_id, event_type)
);

CREATE INDEX idx_alert_events_incident
    ON alert_events(incident_id);

CREATE INDEX idx_alert_events_rule
    ON alert_events(alert_rule_id);
