-- ============================================================================
-- V67: HR Employee Onboarding
-- ============================================================================
CREATE TABLE IF NOT EXISTS public.hr_onboarding_case (
    id BIGSERIAL PRIMARY KEY,
    created_by character varying(255),
    last_modified_by character varying(255),
    created_date timestamp without time zone,
    last_modified_date timestamp without time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false,
    active boolean DEFAULT true,
    employee_id bigint NOT NULL,
    employee_name character varying(255),
    employee_number character varying(100),
    email character varying(255),
    position_title character varying(255),
    department_name character varying(255),
    vacancy_id bigint,
    vacancy_title character varying(255),
    vacancy_source character varying(50),
    joining_date date,
    start_date date,
    completed_date date,
    status character varying(30) DEFAULT 'IN_PROGRESS',
    progress integer DEFAULT 0,
    notes text
);

CREATE TABLE IF NOT EXISTS public.hr_onboarding_task (
    id BIGSERIAL PRIMARY KEY,
    created_by character varying(255),
    last_modified_by character varying(255),
    created_date timestamp without time zone,
    last_modified_date timestamp without time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false,
    active boolean DEFAULT true,
    case_id bigint NOT NULL REFERENCES public.hr_onboarding_case(id) ON DELETE CASCADE,
    title character varying(255) NOT NULL,
    category character varying(80),
    description text,
    due_date date,
    status character varying(30) DEFAULT 'PENDING',
    assigned_to character varying(255),
    completed_date date,
    sort_order integer DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_hr_onboarding_task_case ON public.hr_onboarding_task(case_id);
CREATE INDEX IF NOT EXISTS idx_hr_onboarding_case_employee ON public.hr_onboarding_case(employee_id);
