-- ============================================================================
-- Edupack ERP - V23: Per-user appearance and UI preferences
-- ============================================================================
-- Stores user-scoped preference key/value pairs (appearance theme, accent,
-- background, glass recipe, taskbar behaviour). The Angular UI falls back to
-- its built-in defaults when a user has no saved row.
-- ============================================================================

CREATE TABLE IF NOT EXISTS public.user_preferences (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    user_id             bigint NOT NULL,
    category            character varying(64) NOT NULL,
    pref_key            character varying(128) NOT NULL,
    pref_value          text
);

CREATE UNIQUE INDEX IF NOT EXISTS uk_user_preferences_user_category_key
    ON public.user_preferences (user_id, category, pref_key);

CREATE INDEX IF NOT EXISTS idx_user_preferences_user
    ON public.user_preferences (user_id);

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'fk_user_preferences_user'
    ) THEN
        ALTER TABLE public.user_preferences
            ADD CONSTRAINT fk_user_preferences_user
            FOREIGN KEY (user_id) REFERENCES public.users (id) ON DELETE CASCADE;
    END IF;
END $$;
