-- ============================================================================
-- Edupack ERP - V40: AI runtime settings and audit
-- ============================================================================
-- DB-backed overrides for AI runtime tuning. Effective value precedence is:
--   defaults (application.yml / environment) -> database override.
-- Every change is audited.

CREATE TABLE IF NOT EXISTS ai_system_setting (
    setting_key  VARCHAR(120) PRIMARY KEY,
    value_json   TEXT NOT NULL,
    updated_by   VARCHAR(255),
    updated_at   TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS ai_settings_audit (
    id           BIGSERIAL PRIMARY KEY,
    setting_key  VARCHAR(120) NOT NULL,
    old_value    TEXT,
    new_value    TEXT,
    changed_by   VARCHAR(255),
    changed_at   TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS ix_ai_settings_audit_key
    ON ai_settings_audit (setting_key, changed_at DESC);
