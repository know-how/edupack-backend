-- ============================================================================
-- Edupack ERP - V65: Backfill NULL optimistic-lock versions
-- ============================================================================
-- Several reference tables were populated by SQL seed migrations without the
-- BaseEntity `version` column, leaving version = NULL. Hibernate's @Version
-- increment fails with a NullPointerException when those rows are later
-- updated (e.g. ledger_account balances during journal posting). Normalise
-- every version column in the public schema to 0 where it is NULL.

DO $$
DECLARE
    r record;
BEGIN
    FOR r IN
        SELECT table_name
        FROM information_schema.columns
        WHERE table_schema = 'public' AND column_name = 'version'
    LOOP
        EXECUTE format('UPDATE public.%I SET version = 0 WHERE version IS NULL', r.table_name);
    END LOOP;
END $$;
