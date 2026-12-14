CREATE TABLE monitorings (
    id BIGSERIAL PRIMARY KEY,
    endpoint_id BIGINT NOT NULL,
    interval_minutes INTEGER NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uk_monitorings_endpoint
        UNIQUE (endpoint_id),

    CONSTRAINT fk_monitorings_endpoint
        FOREIGN KEY (endpoint_id)
        REFERENCES api_endpoints(id)
        ON DELETE CASCADE
);

CREATE INDEX idx_monitorings_endpoint
    ON monitorings(endpoint_id);