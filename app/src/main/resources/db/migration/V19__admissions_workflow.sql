-- ============================================================================
-- Edupack ERP - V19: Admissions workflow
-- ============================================================================
-- Completes the Admissions vertical slice used by the Angular admissions
-- screens: intake sessions, program quotas, interviews, offers, applicant
-- documents and pipeline state on the applicant record.
--
-- Rules:
--   * NEVER edit this file once applied.
--   * ddl-auto=validate requires these column names/types to match the entities.
-- ============================================================================

-- ---------------------------------------------------------------------------
-- Applicant pipeline + links
-- ---------------------------------------------------------------------------
ALTER TABLE public.admission_student ADD COLUMN IF NOT EXISTS application_code character varying(255);
ALTER TABLE public.admission_student ADD COLUMN IF NOT EXISTS pipeline_status character varying(40);
ALTER TABLE public.admission_student ADD COLUMN IF NOT EXISTS program_id bigint;
ALTER TABLE public.admission_student ADD COLUMN IF NOT EXISTS session_id bigint;
ALTER TABLE public.admission_student ADD COLUMN IF NOT EXISTS stage_id bigint;

CREATE INDEX IF NOT EXISTS idx_admission_student_pipeline_status ON public.admission_student (pipeline_status);
CREATE INDEX IF NOT EXISTS idx_admission_student_program_id ON public.admission_student (program_id);
CREATE INDEX IF NOT EXISTS idx_admission_student_session_id ON public.admission_student (session_id);

-- ---------------------------------------------------------------------------
-- Stage metadata (workflow stage type / final flag / description)
-- ---------------------------------------------------------------------------
ALTER TABLE public.admission_stage ADD COLUMN IF NOT EXISTS description character varying(500);
ALTER TABLE public.admission_stage ADD COLUMN IF NOT EXISTS stage_type character varying(30);
ALTER TABLE public.admission_stage ADD COLUMN IF NOT EXISTS is_final boolean DEFAULT false;

-- ---------------------------------------------------------------------------
-- Intake sessions
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.admission_session (
    id                      BIGSERIAL PRIMARY KEY,
    active                  boolean DEFAULT true,
    created_by              character varying(255),
    created_date            timestamp(6) without time zone,
    deleted                 boolean DEFAULT false,
    last_modified_by        character varying(255),
    last_modified_date      timestamp(6) without time zone,
    version                 integer,
    name                    character varying(255) NOT NULL,
    academic_year_id        bigint,
    start_date              date,
    end_date                date,
    application_fee_amount  double precision,
    status                  character varying(20) DEFAULT 'Open'
);

CREATE INDEX IF NOT EXISTS idx_admission_session_academic_year ON public.admission_session (academic_year_id);

-- ---------------------------------------------------------------------------
-- Seats per program / session
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.admission_program_quota (
    id                       BIGSERIAL PRIMARY KEY,
    active                   boolean DEFAULT true,
    created_by               character varying(255),
    created_date             timestamp(6) without time zone,
    deleted                  boolean DEFAULT false,
    last_modified_by         character varying(255),
    last_modified_date       timestamp(6) without time zone,
    version                  integer,
    program_id               bigint NOT NULL,
    session_id               bigint NOT NULL,
    total_seats              integer DEFAULT 0,
    reserved_seats           integer DEFAULT 0,
    waitlist_limit           integer DEFAULT 0,
    current_admitted_count   integer DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_admission_program_quota_program ON public.admission_program_quota (program_id);
CREATE INDEX IF NOT EXISTS idx_admission_program_quota_session ON public.admission_program_quota (session_id);

-- ---------------------------------------------------------------------------
-- Interviews
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.admission_interview (
    id              BIGSERIAL PRIMARY KEY,
    active          boolean DEFAULT true,
    created_by      character varying(255),
    created_date    timestamp(6) without time zone,
    deleted         boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version         integer,
    student_id      bigint NOT NULL,
    program_id      bigint,
    scheduled_date  timestamp(6) without time zone,
    interviewer     character varying(255),
    location        character varying(255),
    score           integer,
    comments        character varying(2000),
    status          character varying(30) DEFAULT 'SCHEDULED'
);

CREATE INDEX IF NOT EXISTS idx_admission_interview_student ON public.admission_interview (student_id);
CREATE INDEX IF NOT EXISTS idx_admission_interview_status ON public.admission_interview (status);

-- ---------------------------------------------------------------------------
-- Offers
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.admission_offer (
    id              BIGSERIAL PRIMARY KEY,
    active          boolean DEFAULT true,
    created_by      character varying(255),
    created_date    timestamp(6) without time zone,
    deleted         boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version         integer,
    student_id      bigint NOT NULL,
    program_id      bigint,
    date_issued     date,
    expiry_date     date,
    status          character varying(30) DEFAULT 'Generated'
);

CREATE INDEX IF NOT EXISTS idx_admission_offer_student ON public.admission_offer (student_id);
CREATE INDEX IF NOT EXISTS idx_admission_offer_status ON public.admission_offer (status);

-- ---------------------------------------------------------------------------
-- Applicant documents
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.admission_applicant_document (
    id              BIGSERIAL PRIMARY KEY,
    active          boolean DEFAULT true,
    created_by      character varying(255),
    created_date    timestamp(6) without time zone,
    deleted         boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version         integer,
    student_id      bigint NOT NULL,
    document_type   character varying(255),
    status          character varying(30) DEFAULT 'PENDING',
    link            character varying(500),
    uploaded_date   date
);

CREATE INDEX IF NOT EXISTS idx_admission_applicant_document_student ON public.admission_applicant_document (student_id);
CREATE INDEX IF NOT EXISTS idx_admission_applicant_document_status ON public.admission_applicant_document (status);
