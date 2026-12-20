-- ============================================================================
-- V74: Dedicated tenant discriminator column
-- Some entities (campus, legal_entity, accreditation, institute_value,
-- institute_license) already own a semantic institute_id foreign key, so the
-- Hibernate @TenantId discriminator lives in tenant_id instead.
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
        EXECUTE format('ALTER TABLE public.%I ADD COLUMN IF NOT EXISTS tenant_id bigint', r.table_name);
        EXECUTE format('UPDATE public.%I SET tenant_id = 1 WHERE tenant_id IS NULL', r.table_name);
        EXECUTE format('ALTER TABLE public.%I ALTER COLUMN tenant_id SET DEFAULT 1', r.table_name);
    END LOOP;
END $$;

CREATE INDEX IF NOT EXISTS idx_users_tenant ON public.users(tenant_id);
CREATE INDEX IF NOT EXISTS idx_admission_student_tenant ON public.admission_student(tenant_id);
CREATE INDEX IF NOT EXISTS idx_human_resource_employee_tenant ON public.human_resource_employee(tenant_id);
CREATE INDEX IF NOT EXISTS idx_event_management_event_tenant ON public.event_management_event(tenant_id);
