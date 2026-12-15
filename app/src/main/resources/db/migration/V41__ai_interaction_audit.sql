-- ============================================================================
-- Edupack ERP - V41: AI interaction audit
-- ============================================================================
-- Governance trail for AI answers: what was asked, which provider/model and
-- tools were used, citations, confidence, latency and outcome.

CREATE TABLE IF NOT EXISTS ai_interaction_audit (
    id                BIGSERIAL PRIMARY KEY,
    interaction_type  VARCHAR(32) NOT NULL,
    actor             VARCHAR(255),
    question          TEXT,
    answer            TEXT,
    provider          VARCHAR(120),
    model             VARCHAR(160),
    tool_name         VARCHAR(64),
    tool_arguments    TEXT,
    citations         INTEGER,
    confidence        DOUBLE PRECISION,
    latency_ms        INTEGER,
    success           BOOLEAN NOT NULL,
    error_message     VARCHAR(2000),
    created_at        TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS ix_ai_interaction_created
    ON ai_interaction_audit (created_at DESC);

CREATE INDEX IF NOT EXISTS ix_ai_interaction_type
    ON ai_interaction_audit (interaction_type, created_at DESC);

CREATE INDEX IF NOT EXISTS ix_ai_interaction_actor
    ON ai_interaction_audit (actor, created_at DESC);
