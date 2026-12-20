-- ============================================================================
-- V72: Institute tenant foundation
-- Adds institute_id to every BaseEntity table and assigns existing records to
-- the default institute (id = 1). Hibernate discriminator multi-tenancy
-- (@TenantId) then automatically scopes reads, updates and inserts per tenant.
-- ============================================================================
DO $$
DECLARE
    r RECORD;
BEGIN
    FOR r IN
        SELECT c.table_name
        FROM information_schema.columns c
        WHERE c.table_schema = 'public'
          AND c.column_name = 'created_date'
          AND c.table_name <> 'flyway_schema_history'
    LOOP
        EXECUTE format('ALTER TABLE public.%I ADD COLUMN IF NOT EXISTS institute_id bigint', r.table_name);
        EXECUTE format('UPDATE public.%I SET institute_id = 1 WHERE institute_id IS NULL', r.table_name);
        EXECUTE format('ALTER TABLE public.%I ALTER COLUMN institute_id SET DEFAULT 1', r.table_name);
    END LOOP;
END $$;

CREATE INDEX IF NOT EXISTS idx_users_institute ON public.users(institute_id);
CREATE INDEX IF NOT EXISTS idx_admission_student_institute ON public.admission_student(institute_id);
CREATE INDEX IF NOT EXISTS idx_human_resource_employee_institute ON public.human_resource_employee(institute_id);
CREATE INDEX IF NOT EXISTS idx_event_management_event_institute ON public.event_management_event(institute_id);
