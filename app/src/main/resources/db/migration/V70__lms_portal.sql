-- ============================================================================
-- V70: Lecturer & Student Portal LMS tables
-- ============================================================================
CREATE TABLE IF NOT EXISTS public.lms_course_content (
    id BIGSERIAL PRIMARY KEY,
    created_by character varying(255),
    last_modified_by character varying(255),
    created_date timestamp without time zone,
    last_modified_date timestamp without time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false,
    active boolean DEFAULT true,
    course_id bigint NOT NULL,
    lecturer_id bigint,
    title character varying(255) NOT NULL,
    content_type character varying(30) DEFAULT 'DOCUMENT',
    description text,
    file_url character varying(1000),
    external_url character varying(1000),
    published boolean DEFAULT true,
    published_date date
);

CREATE TABLE IF NOT EXISTS public.lms_assignment (
    id BIGSERIAL PRIMARY KEY,
    created_by character varying(255),
    last_modified_by character varying(255),
    created_date timestamp without time zone,
    last_modified_date timestamp without time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false,
    active boolean DEFAULT true,
    course_id bigint NOT NULL,
    lecturer_id bigint,
    title character varying(255) NOT NULL,
    description text,
    assignment_type character varying(30) DEFAULT 'ASSIGNMENT',
    max_score numeric(19,4) DEFAULT 100,
    due_date timestamp without time zone,
    published boolean DEFAULT false,
    attachment_url character varying(1000),
    academic_year_id bigint,
    semester_id bigint
);

CREATE TABLE IF NOT EXISTS public.lms_submission (
    id BIGSERIAL PRIMARY KEY,
    created_by character varying(255),
    last_modified_by character varying(255),
    created_date timestamp without time zone,
    last_modified_date timestamp without time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false,
    active boolean DEFAULT true,
    assignment_id bigint NOT NULL,
    student_id bigint NOT NULL,
    course_id bigint,
    student_name character varying(255),
    content text,
    file_url character varying(1000),
    submitted_at timestamp without time zone,
    status character varying(30) DEFAULT 'SUBMITTED',
    score numeric(19,4),
    feedback text,
    graded_at timestamp without time zone,
    graded_by character varying(255)
);

CREATE TABLE IF NOT EXISTS public.lms_classroom (
    id BIGSERIAL PRIMARY KEY,
    created_by character varying(255),
    last_modified_by character varying(255),
    created_date timestamp without time zone,
    last_modified_date timestamp without time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false,
    active boolean DEFAULT true,
    course_id bigint NOT NULL,
    lecturer_id bigint,
    title character varying(255) NOT NULL,
    description text,
    platform character varying(40) DEFAULT 'EDUPACK_MEET',
    meeting_link character varying(1000),
    scheduled_start timestamp without time zone,
    scheduled_end timestamp without time zone,
    status character varying(30) DEFAULT 'SCHEDULED',
    recording_url character varying(1000),
    notes text
);

CREATE INDEX IF NOT EXISTS idx_lms_content_course ON public.lms_course_content(course_id);
CREATE INDEX IF NOT EXISTS idx_lms_assignment_course ON public.lms_assignment(course_id);
CREATE INDEX IF NOT EXISTS idx_lms_submission_assignment ON public.lms_submission(assignment_id);
CREATE INDEX IF NOT EXISTS idx_lms_submission_student ON public.lms_submission(student_id);
CREATE INDEX IF NOT EXISTS idx_lms_classroom_course ON public.lms_classroom(course_id);
