-- ============================================================================
-- Edupack ERP - V39: AI model management
-- ============================================================================
-- Adds task-based routing (CHAT/EMBEDDING/VISION), model lifecycle flags
-- (state, visibility, default, role restrictions) and provider health history.

ALTER TABLE ai_models
    ADD COLUMN IF NOT EXISTS state VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    ADD COLUMN IF NOT EXISTS visible_to_users BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN IF NOT EXISTS is_default BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS allowed_roles VARCHAR(1000) NOT NULL DEFAULT '';

ALTER TABLE ai_providers
    ADD COLUMN IF NOT EXISTS is_connected BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS last_tested_at TIMESTAMP WITH TIME ZONE;

CREATE TABLE IF NOT EXISTS ai_task_mapping (
    task_type    VARCHAR(32) PRIMARY KEY,
    provider_id  VARCHAR(64) NOT NULL,
    model_id     VARCHAR(120) NOT NULL,
    is_active    BOOLEAN NOT NULL DEFAULT TRUE,
    updated_at   TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ai_task_provider
        FOREIGN KEY (provider_id) REFERENCES ai_providers (provider_id) ON DELETE CASCADE,
    CONSTRAINT fk_ai_task_model
        FOREIGN KEY (provider_id, model_id)
            REFERENCES ai_models (provider_id, model_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS ai_provider_health (
    id             BIGSERIAL PRIMARY KEY,
    provider_id    VARCHAR(64) NOT NULL REFERENCES ai_providers (provider_id) ON DELETE CASCADE,
    model_id       VARCHAR(120),
    status         VARCHAR(16) NOT NULL,
    latency_ms     INTEGER,
    success        BOOLEAN NOT NULL,
    error_message  VARCHAR(1000),
    checked_at     TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS ix_ai_provider_health_provider
    ON ai_provider_health (provider_id, checked_at DESC);
