-- ============================================================================
-- V69: Relax legacy one-to-one unique constraints on shared demo data
-- ============================================================================
-- Student progression belongs to a student for an academic year: many students
-- share the same year, so the column cannot be unique.
ALTER TABLE public.student_progression DROP CONSTRAINT IF EXISTS uk_juokb61y471a50gtp406vivn;

-- Leave balances/applications are many per leave type and per employee.
ALTER TABLE public.human_resource_leave_balance DROP CONSTRAINT IF EXISTS uk_ja0klnnesynhjhcerhfxcvcpy;
ALTER TABLE public.human_resource_leave_application DROP CONSTRAINT IF EXISTS uk_fx1eeocynwxxepgmic0newna3;
ALTER TABLE public.human_resource_leave_application DROP CONSTRAINT IF EXISTS uk_pblval58cwlhgrnodcwjexd52;
