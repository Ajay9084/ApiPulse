CREATE TABLE user_organizations (
    id BIGSERIAL PRIMARY KEY,

    user_id BIGINT NOT NULL,

    organization_id BIGINT NOT NULL,

    role VARCHAR(20) NOT NULL,

    is_active BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_user_organizations_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_user_organizations_organization
        FOREIGN KEY (organization_id)
        REFERENCES organizations(id)
        ON DELETE CASCADE,

    CONSTRAINT uk_user_organization
        UNIQUE (user_id, organization_id)
);

CREATE INDEX idx_user_organizations_user
    ON user_organizations(user_id);

CREATE INDEX idx_user_organizations_organization
    ON user_organizations(organization_id);


-- Migrate existing user -> organization relationships
INSERT INTO user_organizations (
    user_id,
    organization_id,
    role,
    is_active
)
SELECT
    id,
    organization_id,
    CASE
        WHEN role = 'USER' THEN 'MEMBER'
        WHEN role = 'ADMIN' THEN 'ADMIN'
        ELSE role
    END,
    is_active
FROM users
WHERE organization_id IS NOT NULL;