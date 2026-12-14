-- =========================================================
-- Notifications table
-- Stores notification details and current delivery status
-- =========================================================

CREATE TABLE notifications (
    id BIGSERIAL PRIMARY KEY,

    incident_id BIGINT NOT NULL,

    notification_type VARCHAR(20) NOT NULL,

    recipient VARCHAR(320) NOT NULL,

    subject VARCHAR(255) NOT NULL,

    message TEXT NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    sent_at TIMESTAMP,

    error_message TEXT,

    CONSTRAINT fk_notifications_incident
        FOREIGN KEY (incident_id)
        REFERENCES incidents(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_notifications_type
        CHECK (
            notification_type IN ('EMAIL', 'SLACK', 'WEBHOOK')
        ),

    CONSTRAINT chk_notifications_status
        CHECK (
            status IN ('PENDING', 'SENT', 'FAILED')
        )
);

CREATE INDEX idx_notifications_incident
    ON notifications(incident_id);

CREATE INDEX idx_notifications_status
    ON notifications(status);

CREATE INDEX idx_notifications_created_at
    ON notifications(created_at);


-- =========================================================
-- Notification history table
-- Stores individual notification delivery attempts
-- =========================================================

CREATE TABLE notification_history (
    id BIGSERIAL PRIMARY KEY,

    notification_id BIGINT NOT NULL,

    attempt_number INTEGER NOT NULL,

    status VARCHAR(20) NOT NULL,

    error_message TEXT,

    attempted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_notification_history_notification
        FOREIGN KEY (notification_id)
        REFERENCES notifications(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_notification_history_status
        CHECK (
            status IN ('PENDING', 'SENT', 'FAILED')
        ),

    CONSTRAINT chk_notification_history_attempt
        CHECK (attempt_number > 0),

    CONSTRAINT uk_notification_history_attempt
        UNIQUE (notification_id, attempt_number)
);

CREATE INDEX idx_notification_history_notification
    ON notification_history(notification_id);

CREATE INDEX idx_notification_history_attempted_at
    ON notification_history(attempted_at);