CREATE TABLE api_endpoints (
    id BIGSERIAL PRIMARY KEY,

    project_id BIGINT NOT NULL,

    name VARCHAR(100) NOT NULL,

    url VARCHAR(500) NOT NULL,

    method VARCHAR(10) NOT NULL,

    headers TEXT,

    request_body TEXT,

    expected_status_code INTEGER NOT NULL,

    timeout INTEGER NOT NULL,

    is_active BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_api_endpoints_project
        FOREIGN KEY (project_id)
        REFERENCES projects(id)
        ON DELETE CASCADE
);

CREATE INDEX idx_api_endpoints_project
    ON api_endpoints(project_id);