CREATE TABLE app_users
(
    id            BIGSERIAL PRIMARY KEY,
    full_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    enabled       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP    NOT NULL,
    updated_at    TIMESTAMP    NOT NULL
);

CREATE INDEX idx_app_user_email
    ON app_users (email);

CREATE TABLE user_roles
(
    user_id BIGINT      NOT NULL,
    role    VARCHAR(50) NOT NULL,

    CONSTRAINT fk_user_roles_user
        FOREIGN KEY (user_id)
            REFERENCES app_users (id)
            ON DELETE CASCADE,

    CONSTRAINT uk_user_role
        UNIQUE (user_id, role)
);

CREATE TABLE refresh_tokens
(
    id         BIGSERIAL PRIMARY KEY,
    token_hash VARCHAR(64) NOT NULL UNIQUE,
    user_id    BIGINT      NOT NULL,
    expires_at TIMESTAMP   NOT NULL,
    revoked    BOOLEAN     NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP   NOT NULL,

    CONSTRAINT fk_refresh_token_user
        FOREIGN KEY (user_id)
            REFERENCES app_users (id)
            ON DELETE CASCADE
);

CREATE INDEX idx_refresh_token_hash
    ON refresh_tokens (token_hash);

CREATE INDEX idx_refresh_token_user
    ON refresh_tokens (user_id);

ALTER TABLE incidents
    ADD COLUMN reporter_id BIGINT;

INSERT INTO app_users
(
    full_name,
    email,
    password_hash,
    enabled,
    created_at,
    updated_at
)
SELECT
    'Migrated User',
    'migrated.user@resolveai.local',
    '$2a$12$B6N9x3bZ8RQwPj4sV5e6yuOxqQY7yD0zMw0JuO14T.S8M8HjP0v2K',
    FALSE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE EXISTS (
    SELECT 1
    FROM incidents
);

UPDATE incidents
SET reporter_id =
        (
            SELECT id
            FROM app_users
            WHERE email =
                  'migrated.user@resolveai.local'
        )
WHERE reporter_id IS NULL;

ALTER TABLE incidents
    ALTER COLUMN reporter_id SET NOT NULL;

ALTER TABLE incidents
    ADD CONSTRAINT fk_incident_reporter
        FOREIGN KEY (reporter_id)
            REFERENCES app_users (id);

CREATE INDEX idx_incident_reporter
    ON incidents (reporter_id);