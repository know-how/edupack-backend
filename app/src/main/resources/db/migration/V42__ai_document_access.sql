-- ============================================================================
-- Edupack ERP - V42: AI security - document access control
-- ============================================================================
-- Documents are private by default. Visibility:
--   PRIVATE  - owner and admins only
--   MODULE   - anyone with read authority for the document's module
--   ALL      - every authenticated user
-- allowed_roles is an optional comma-separated allow-list of authorities/roles
-- that grants access in addition to the visibility rule.

ALTER TABLE ai_document
    ADD COLUMN IF NOT EXISTS visibility VARCHAR(20) NOT NULL DEFAULT 'PRIVATE',
    ADD COLUMN IF NOT EXISTS allowed_roles VARCHAR(1000) NOT NULL DEFAULT '';

CREATE INDEX IF NOT EXISTS ix_ai_document_visibility
    ON ai_document (visibility);
