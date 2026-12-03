-- ============================================================================
-- Edupack ERP - V1 baseline (generated 2026-08-13)
-- ============================================================================
-- Immutable schema baseline produced by:
--   1. Clean boot of the application against an empty PostgreSQL database
--      (spring.jpa.hibernate.ddl-auto: update)
--   2. pg_dump --schema-only --no-owner --no-privileges
--   3. Normalization by scripts/generate_v1_baseline.py
--
-- RULES:
--   * NEVER edit this file once applied. Schema changes after V1 are new
--     V{n} migrations.
--   * spring.jpa.hibernate.ddl-auto is 'validate': entity mappings must
--     match this schema exactly.
-- ============================================================================

--


--
-- Name: admission_academic_year; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.admission_academic_year (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    semester_end date,
    semester_start date NOT NULL,
    year date NOT NULL
);


--
-- Name: admission_academic_year_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.admission_academic_year_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: admission_academic_year_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.admission_academic_year_id_seq OWNED BY public.admission_academic_year.id;


--
-- Name: admission_academic_year_semester; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.admission_academic_year_semester (
    admission_academic_year_id bigint CONSTRAINT admission_academic_year_sem_admission_academic_year_id_not_null NOT NULL,
    semester_id bigint NOT NULL
);


--
-- Name: admission_program; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.admission_program (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    application_closing_date date,
    application_start_date date,
    program_id bigint
);


--
-- Name: admission_program_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.admission_program_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: admission_program_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.admission_program_id_seq OWNED BY public.admission_program.id;


--
-- Name: admission_selection_critea; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.admission_selection_critea (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    description character varying(255),
    formula character varying(255),
    name character varying(255)
);


--
-- Name: admission_selection_critea_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.admission_selection_critea_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: admission_selection_critea_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.admission_selection_critea_id_seq OWNED BY public.admission_selection_critea.id;


--
-- Name: admission_semester; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.admission_semester (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    description character varying(255),
    name character varying(255) NOT NULL
);


--
-- Name: admission_semester_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.admission_semester_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: admission_semester_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.admission_semester_id_seq OWNED BY public.admission_semester.id;


--
-- Name: admission_stage; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.admission_stage (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    name character varying(255),
    priority integer NOT NULL
);


--
-- Name: admission_stage_approver; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.admission_stage_approver (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    stage_id bigint
);


--
-- Name: admission_stage_approver_employee; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.admission_stage_approver_employee (
    admission_stage_approver_id bigint CONSTRAINT admission_stage_approver_em_admission_stage_approver_i_not_null NOT NULL,
    employee_id bigint NOT NULL
);


--
-- Name: admission_stage_approver_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.admission_stage_approver_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: admission_stage_approver_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.admission_stage_approver_id_seq OWNED BY public.admission_stage_approver.id;


--
-- Name: admission_stage_history; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.admission_stage_history (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    comment character varying(255),
    outcome character varying(255),
    employee_id bigint,
    stage_id bigint,
    student_id bigint
);


--
-- Name: admission_stage_history_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.admission_stage_history_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: admission_stage_history_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.admission_stage_history_id_seq OWNED BY public.admission_stage_history.id;


--
-- Name: admission_stage_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.admission_stage_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: admission_stage_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.admission_stage_id_seq OWNED BY public.admission_stage.id;


--
-- Name: admission_student; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.admission_student (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    altcontact character varying(255),
    application_date date,
    application_status character varying(255),
    contact character varying(255),
    email character varying(255),
    firstname character varying(255),
    gender character varying(255),
    is_active boolean,
    lastname character varying(255),
    middlename character varying(255),
    national_id character varying(255),
    nationality character varying(255),
    physical_address character varying(255),
    student_number character varying(255),
    CONSTRAINT admission_student_application_status_check CHECK (((application_status)::text = ANY ((ARRAY['NewApplicant'::character varying, 'Processing'::character varying, 'Accepted'::character varying, 'Rejected'::character varying, 'OnHold'::character varying, 'Returned'::character varying])::text[]))),
    CONSTRAINT admission_student_gender_check CHECK (((gender)::text = ANY ((ARRAY['MALE'::character varying, 'FEMALE'::character varying, 'OTHER'::character varying])::text[])))
);


--
-- Name: admission_student_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.admission_student_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: admission_student_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.admission_student_id_seq OWNED BY public.admission_student.id;


--
-- Name: admission_student_next_of_keen; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.admission_student_next_of_keen (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    fullname character varying(255),
    gender character varying(255),
    phone_number character varying(255),
    relationship character varying(255),
    student_id bigint,
    CONSTRAINT admission_student_next_of_keen_gender_check CHECK (((gender)::text = ANY ((ARRAY['MALE'::character varying, 'FEMALE'::character varying, 'OTHER'::character varying])::text[])))
);


--
-- Name: admission_student_next_of_keen_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.admission_student_next_of_keen_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: admission_student_next_of_keen_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.admission_student_next_of_keen_id_seq OWNED BY public.admission_student_next_of_keen.id;


--
-- Name: admission_student_qualification; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.admission_student_qualification (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    certificate character varying(255),
    file character varying(255),
    student_id bigint
);


--
-- Name: admission_student_qualification_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.admission_student_qualification_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: admission_student_qualification_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.admission_student_qualification_id_seq OWNED BY public.admission_student_qualification.id;


--
-- Name: authority; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.authority (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    name character varying(255) NOT NULL
);


--
-- Name: authority_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.authority_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: authority_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.authority_id_seq OWNED BY public.authority.id;


--
-- Name: authority_route; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.authority_route (
    authority_id bigint NOT NULL,
    route_id bigint NOT NULL
);


--
-- Name: banks; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.banks (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    code character varying(255),
    name character varying(255) NOT NULL
);


--
-- Name: banks_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.banks_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: banks_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.banks_id_seq OWNED BY public.banks.id;


--
-- Name: book_authors; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.book_authors (
    book_id bigint NOT NULL,
    author_id bigint NOT NULL
);


--
-- Name: book_categories; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.book_categories (
    book_id bigint NOT NULL,
    category_id bigint NOT NULL
);


--
-- Name: campus; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.campus (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    address character varying(255),
    city character varying(255),
    code character varying(255) NOT NULL,
    country character varying(255),
    name character varying(255) NOT NULL,
    institute_id bigint
);


--
-- Name: campus_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.campus_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: campus_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.campus_id_seq OWNED BY public.campus.id;


--
-- Name: country; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.country (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    name character varying(255) NOT NULL
);


--
-- Name: country_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.country_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: country_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.country_id_seq OWNED BY public.country.id;


--
-- Name: curriculum_category; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.curriculum_category (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    category character varying(255),
    description character varying(255)
);


--
-- Name: curriculum_category_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.curriculum_category_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: curriculum_category_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.curriculum_category_id_seq OWNED BY public.curriculum_category.id;


--
-- Name: curriculum_course; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.curriculum_course (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    code character varying(255),
    description character varying(255),
    syllabus character varying(255),
    title character varying(255),
    curriculum_outcome_id bigint,
    curriculum_program_id bigint NOT NULL,
    instructor_id bigint
);


--
-- Name: curriculum_course_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.curriculum_course_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: curriculum_course_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.curriculum_course_id_seq OWNED BY public.curriculum_course.id;


--
-- Name: curriculum_course_resource; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.curriculum_course_resource (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    course_video_link character varying(255),
    elibrary_link character varying(255),
    name character varying(255),
    curriculum_course_id bigint
);


--
-- Name: curriculum_course_resource_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.curriculum_course_resource_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: curriculum_course_resource_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.curriculum_course_resource_id_seq OWNED BY public.curriculum_course_resource.id;


--
-- Name: curriculum_course_section; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.curriculum_course_section (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    code character varying(255),
    title character varying(255),
    curriculum_outcome_id bigint,
    curriculum_program_id bigint
);


--
-- Name: curriculum_course_section_employee; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.curriculum_course_section_employee (
    curriculum_course_section_id bigint CONSTRAINT curriculum_course_section_e_curriculum_course_section__not_null NOT NULL,
    employee_id bigint NOT NULL
);


--
-- Name: curriculum_course_section_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.curriculum_course_section_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: curriculum_course_section_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.curriculum_course_section_id_seq OWNED BY public.curriculum_course_section.id;


--
-- Name: curriculum_grading_criteria; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.curriculum_grading_criteria (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    description character varying(255) NOT NULL,
    title character varying(255) NOT NULL,
    weight integer NOT NULL
);


--
-- Name: curriculum_grading_criteria_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.curriculum_grading_criteria_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: curriculum_grading_criteria_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.curriculum_grading_criteria_id_seq OWNED BY public.curriculum_grading_criteria.id;


--
-- Name: curriculum_outcome; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.curriculum_outcome (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    assessment_method character varying(255),
    description character varying(255),
    level character varying(255),
    title character varying(255),
    category_id bigint,
    grading_id bigint
);


--
-- Name: curriculum_outcome_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.curriculum_outcome_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: curriculum_outcome_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.curriculum_outcome_id_seq OWNED BY public.curriculum_outcome.id;


--
-- Name: curriculum_program; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.curriculum_program (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    code character varying(255) NOT NULL,
    description character varying(255),
    duration character varying(255),
    name character varying(255),
    study_mode character varying(255),
    curriculum_outcome_id bigint,
    sub_department_id bigint NOT NULL,
    CONSTRAINT curriculum_program_study_mode_check CHECK (((study_mode)::text = ANY ((ARRAY['BLOCK_RELEASE'::character varying, 'CONVECTIONAL'::character varying, 'PARALLEL'::character varying])::text[])))
);


--
-- Name: curriculum_program_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.curriculum_program_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: curriculum_program_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.curriculum_program_id_seq OWNED BY public.curriculum_program.id;


--
-- Name: curriculum_rubic; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.curriculum_rubic (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    description character varying(255) NOT NULL,
    level integer NOT NULL,
    title character varying(255) NOT NULL,
    grading_criteria_id bigint
);


--
-- Name: curriculum_rubic_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.curriculum_rubic_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: curriculum_rubic_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.curriculum_rubic_id_seq OWNED BY public.curriculum_rubic.id;


--
-- Name: ebmacademic_misconduct_case; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ebmacademic_misconduct_case (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    alleged_infraction text NOT NULL,
    board_decision text,
    committee_recommendation text,
    decision_date timestamp(6) without time zone,
    evidence text NOT NULL,
    misconduct_status character varying(255),
    penalty_applied character varying(255),
    reporting_date timestamp(6) without time zone,
    curriculum_course_id bigint,
    reported_by_id bigint,
    student_id bigint,
    CONSTRAINT ebmacademic_misconduct_case_misconduct_status_check CHECK (((misconduct_status)::text = ANY ((ARRAY['REPORTED'::character varying, 'INVESTIGATED'::character varying, 'HEARING_HELD'::character varying, 'RECOMMENDED_TO_BOARD'::character varying, 'APPROVED_PENALTY'::character varying, 'CLEARED'::character varying])::text[]))),
    CONSTRAINT ebmacademic_misconduct_case_penalty_applied_check CHECK (((penalty_applied)::text = ANY ((ARRAY['WARNING'::character varying, 'FAILED_ASSESSMENT'::character varying, 'FAILED_MODULE'::character varying, 'SUSPENSION'::character varying, 'EXPULSION'::character varying])::text[])))
);


--
-- Name: ebmacademic_misconduct_case_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ebmacademic_misconduct_case_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ebmacademic_misconduct_case_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.ebmacademic_misconduct_case_id_seq OWNED BY public.ebmacademic_misconduct_case.id;


--
-- Name: ebmappeal; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ebmappeal (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    committee_recommendation text,
    decision_date timestamp(6) without time zone,
    final_decision text,
    grounds_for_appeal text NOT NULL,
    status character varying(255) NOT NULL,
    supporting_documents text,
    original_board_decission_id bigint NOT NULL,
    student_id bigint NOT NULL,
    CONSTRAINT ebmappeal_status_check CHECK (((status)::text = ANY ((ARRAY['SUBMITTED'::character varying, 'REVIEWED_BY_COMMITTE'::character varying, 'REJECTED'::character varying, 'UPHELD'::character varying, 'PENDING_BOARD_REVIEW'::character varying])::text[])))
);


--
-- Name: ebmappeal_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ebmappeal_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ebmappeal_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.ebmappeal_id_seq OWNED BY public.ebmappeal.id;


--
-- Name: ebmboard_decision; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ebmboard_decision (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    decision_date timestamp(6) without time zone,
    decision_details text,
    decision_type character varying(255),
    newd_mark double precision,
    oldd_mark double precision,
    course_id bigint,
    meeting_id bigint,
    recorded_by_id bigint,
    student_id bigint,
    CONSTRAINT ebmboard_decision_decision_type_check CHECK (((decision_type)::text = ANY ((ARRAY['MARK_APPROVAL'::character varying, 'PROGRESSION'::character varying, 'AWARD'::character varying, 'APPEAL_OUTCOME'::character varying, 'MISCONDUCT_OUTCOME'::character varying, 'SCALING'::character varying, 'EXTERNAL_EXAMINER_REPORT_ACTION'::character varying])::text[])))
);


--
-- Name: ebmboard_decision_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ebmboard_decision_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ebmboard_decision_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.ebmboard_decision_id_seq OWNED BY public.ebmboard_decision.id;


--
-- Name: ebmexamination_board_meeting; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ebmexamination_board_meeting (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    title character varying(200) NOT NULL,
    agenda text,
    location character varying(200),
    meeting_date_time timestamp(6) without time zone,
    minutes text NOT NULL,
    status character varying(255),
    chairperson_id bigint,
    CONSTRAINT ebmexamination_board_meeting_status_check CHECK (((status)::text = ANY ((ARRAY['SCHEDULED'::character varying, 'CONCLUDED'::character varying, 'CANCELLED'::character varying])::text[])))
);


--
-- Name: ebmexamination_board_meeting_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ebmexamination_board_meeting_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ebmexamination_board_meeting_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.ebmexamination_board_meeting_id_seq OWNED BY public.ebmexamination_board_meeting.id;


--
-- Name: ebmexceptional_circumstance; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ebmexceptional_circumstance (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    committee_recommendation text,
    decision_date timestamp(6) without time zone,
    exceptional_circumstance_status character varying(255),
    reason text,
    submission_date timestamp(6) without time zone,
    supporting_documentation text,
    student_id bigint,
    CONSTRAINT ebmexceptional_circumstance_exceptional_circumstance_stat_check CHECK (((exceptional_circumstance_status)::text = ANY ((ARRAY['SUBMITTED'::character varying, 'REVIEWED_BY_COMMITTEE'::character varying, 'RECOMMENDED_TO_BOARD'::character varying, 'APPROVED_BY_BOARD'::character varying, 'REJECTED_BY_BOARD'::character varying, 'ACTIONED'::character varying])::text[])))
);


--
-- Name: ebmexceptional_circumstance_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ebmexceptional_circumstance_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ebmexceptional_circumstance_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.ebmexceptional_circumstance_id_seq OWNED BY public.ebmexceptional_circumstance.id;


--
-- Name: ebmexternal_examiner; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ebmexternal_examiner (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer
);


--
-- Name: ebmexternal_examiner_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ebmexternal_examiner_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ebmexternal_examiner_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.ebmexternal_examiner_id_seq OWNED BY public.ebmexternal_examiner.id;


--
-- Name: ebmexternal_examiner_report; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ebmexternal_examiner_report (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    acknowledgement_date timestamp(6) without time zone,
    report_content text,
    status character varying(255),
    submission_date timestamp(6) without time zone,
    curriculum_course_id bigint,
    ebm_external_examiner_id bigint,
    CONSTRAINT ebmexternal_examiner_report_status_check CHECK (((status)::text = ANY ((ARRAY['SUBMITTED'::character varying, 'ACKNOWLEDGED'::character varying, 'ACTIONED'::character varying])::text[])))
);


--
-- Name: ebmexternal_examiner_report_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ebmexternal_examiner_report_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ebmexternal_examiner_report_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.ebmexternal_examiner_report_id_seq OWNED BY public.ebmexternal_examiner_report.id;


--
-- Name: ebminternal_moderation_report; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ebminternal_moderation_report (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    adjustment_details text,
    adjustments_recommended boolean,
    comments text,
    report_date timestamp(6) without time zone,
    status character varying(255),
    curriculum_course_id bigint,
    moderator_id bigint,
    CONSTRAINT ebminternal_moderation_report_status_check CHECK (((status)::text = ANY ((ARRAY['SUBMITTED'::character varying, 'REVIEWED_BY_CONVENOR'::character varying, 'AWAITING_BOARD'::character varying, 'APPROVED_BY_BOARD'::character varying])::text[])))
);


--
-- Name: ebminternal_moderation_report_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ebminternal_moderation_report_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ebminternal_moderation_report_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.ebminternal_moderation_report_id_seq OWNED BY public.ebminternal_moderation_report.id;


--
-- Name: ebmmodule_mark_submission; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ebmmodule_mark_submission (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    mark_type character varying(255) NOT NULL,
    moderated_mark double precision,
    raw_mark double precision NOT NULL,
    status character varying(255) NOT NULL,
    submission_date timestamp(6) without time zone NOT NULL,
    module_id bigint NOT NULL,
    examiner_id bigint NOT NULL,
    student_id bigint NOT NULL,
    CONSTRAINT ebmmodule_mark_submission_mark_type_check CHECK (((mark_type)::text = ANY ((ARRAY['COURSEWORK'::character varying, 'EXAM'::character varying, 'FINAL_COMBINED'::character varying])::text[]))),
    CONSTRAINT ebmmodule_mark_submission_status_check CHECK (((status)::text = ANY ((ARRAY['PENDING_MODERATION'::character varying, 'MODERATED'::character varying, 'AWAITING_BOARD_APPROVAL'::character varying, 'APPROVED_BY_BOARD'::character varying, 'REJECTED_BY_BOARD'::character varying])::text[])))
);


--
-- Name: ebmmodule_mark_submission_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ebmmodule_mark_submission_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ebmmodule_mark_submission_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.ebmmodule_mark_submission_id_seq OWNED BY public.ebmmodule_mark_submission.id;


--
-- Name: ebmstudent_result; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ebmstudent_result (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    final_mark double precision,
    grade character varying(10),
    passed boolean,
    publication_date timestamp(6) without time zone,
    result_status character varying(255),
    board_decision_id bigint,
    curriculum_course_id bigint,
    semester_id bigint,
    student_id bigint,
    CONSTRAINT ebmstudent_result_result_status_check CHECK (((result_status)::text = ANY ((ARRAY['PROVISIONAL'::character varying, 'FINAL'::character varying, 'RESIT_REQUIRED'::character varying, 'DEFERRED'::character varying, 'WITHDRAWN'::character varying])::text[])))
);


--
-- Name: ebmstudent_result_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ebmstudent_result_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ebmstudent_result_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.ebmstudent_result_id_seq OWNED BY public.ebmstudent_result.id;


--
-- Name: elibrary_digital_file; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.elibrary_digital_file (
    book_id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    file_size_in_mb double precision NOT NULL,
    file_url character varying(255) NOT NULL,
    format character varying(255) NOT NULL
);


--
-- Name: employee_contributions; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.employee_contributions (
    employee_id bigint NOT NULL,
    contribution_id bigint NOT NULL
);


--
-- Name: employee_deductions; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.employee_deductions (
    employee_id bigint NOT NULL,
    deduction_id bigint NOT NULL
);


--
-- Name: exam_management_exam; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.exam_management_exam (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    description character varying(255),
    document_url character varying(255),
    duration_minutes integer NOT NULL,
    end_time timestamp(6) without time zone NOT NULL,
    exam_type character varying(255) NOT NULL,
    start_time timestamp(6) without time zone NOT NULL,
    status character varying(255) NOT NULL,
    title character varying(255) NOT NULL,
    total_marks integer NOT NULL,
    course_id bigint NOT NULL,
    CONSTRAINT exam_management_exam_exam_type_check CHECK (((exam_type)::text = ANY ((ARRAY['MULTIPLE_CHOICE'::character varying, 'TRUE_FALSE'::character varying, 'SHORT_ANSWER'::character varying])::text[]))),
    CONSTRAINT exam_management_exam_status_check CHECK (((status)::text = ANY ((ARRAY['SCHEDULED'::character varying, 'ONGOING'::character varying, 'COMPLETED'::character varying, 'CANCELLED'::character varying])::text[])))
);


--
-- Name: exam_management_exam_attempt; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.exam_management_exam_attempt (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    attempt_number integer,
    end_time timestamp(6) without time zone,
    score integer,
    start_time timestamp(6) without time zone NOT NULL,
    status character varying(255),
    exam_id bigint NOT NULL,
    student_id bigint NOT NULL,
    CONSTRAINT exam_management_exam_attempt_status_check CHECK (((status)::text = ANY ((ARRAY['STARTED'::character varying, 'SUBMITTED'::character varying, 'GRADED'::character varying])::text[])))
);


--
-- Name: exam_management_exam_attempt_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.exam_management_exam_attempt_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: exam_management_exam_attempt_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.exam_management_exam_attempt_id_seq OWNED BY public.exam_management_exam_attempt.id;


--
-- Name: exam_management_exam_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.exam_management_exam_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: exam_management_exam_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.exam_management_exam_id_seq OWNED BY public.exam_management_exam.id;


--
-- Name: exam_management_option; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.exam_management_option (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    is_correct boolean NOT NULL,
    option_text character varying(255) NOT NULL,
    question_id bigint NOT NULL
);


--
-- Name: exam_management_option_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.exam_management_option_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: exam_management_option_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.exam_management_option_id_seq OWNED BY public.exam_management_option.id;


--
-- Name: exam_management_question; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.exam_management_question (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    marks integer NOT NULL,
    question_text text NOT NULL,
    question_type character varying(255) NOT NULL,
    exam_id bigint NOT NULL,
    CONSTRAINT exam_management_question_question_type_check CHECK (((question_type)::text = ANY ((ARRAY['MULTIPLE_CHOICE'::character varying, 'TRUE_FALSE'::character varying, 'SHORT_ANSWER'::character varying, 'DOCUMENT_ESSAY'::character varying])::text[])))
);


--
-- Name: exam_management_question_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.exam_management_question_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: exam_management_question_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.exam_management_question_id_seq OWNED BY public.exam_management_question.id;


--
-- Name: exam_management_student_answer; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.exam_management_student_answer (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    answer_text text,
    is_correct boolean,
    marks_awarded integer,
    exam_attempt_id bigint NOT NULL,
    question_id bigint NOT NULL,
    selected_option_id bigint
);


--
-- Name: exam_management_student_answer_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.exam_management_student_answer_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: exam_management_student_answer_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.exam_management_student_answer_id_seq OWNED BY public.exam_management_student_answer.id;


--
--


--
-- Name: group_authority; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.group_authority (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    authority_id bigint NOT NULL,
    user_group_id bigint NOT NULL
);


--
-- Name: group_authority_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.group_authority_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: group_authority_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.group_authority_id_seq OWNED BY public.group_authority.id;


--
-- Name: holiday_definitions; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.holiday_definitions (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    country_code character varying(2) NOT NULL,
    is_recurring boolean NOT NULL,
    name character varying(255) NOT NULL,
    recurrence_day_of_month integer,
    recurrence_month integer,
    CONSTRAINT holiday_definitions_recurrence_day_of_month_check CHECK (((recurrence_day_of_month <= 31) AND (recurrence_day_of_month >= 1))),
    CONSTRAINT holiday_definitions_recurrence_month_check CHECK (((recurrence_month >= 1) AND (recurrence_month <= 12)))
);


--
-- Name: holiday_definitions_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.holiday_definitions_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: holiday_definitions_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.holiday_definitions_id_seq OWNED BY public.holiday_definitions.id;


--
-- Name: holidays; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.holidays (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    date date NOT NULL,
    definition_id bigint
);


--
-- Name: holidays_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.holidays_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: holidays_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.holidays_id_seq OWNED BY public.holidays.id;


--
-- Name: human_resorce_employment_history; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resorce_employment_history (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    attachment character varying(255),
    effective_form date,
    entry_date date,
    notes character varying(255),
    type character varying(255),
    designation_id bigint,
    human_resource_employee_id bigint
);


--
-- Name: human_resorce_employment_history_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resorce_employment_history_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resorce_employment_history_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resorce_employment_history_id_seq OWNED BY public.human_resorce_employment_history.id;


--
-- Name: human_resource_department; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_department (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    code character varying(255) NOT NULL,
    description character varying(255),
    name character varying(255) NOT NULL,
    department_head_id bigint
);


--
-- Name: human_resource_department_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_department_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_department_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_department_id_seq OWNED BY public.human_resource_department.id;


--
-- Name: human_resource_designation; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_designation (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    description character varying(255) NOT NULL,
    title character varying(255) NOT NULL,
    grade_id bigint,
    pay_grade_id bigint
);


--
-- Name: human_resource_designation_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_designation_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_designation_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_designation_id_seq OWNED BY public.human_resource_designation.id;


--
-- Name: human_resource_employee; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_employee (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    address character varying(255),
    date_of_birth date,
    driver_license_number character varying(255),
    ecnumber character varying(255) NOT NULL,
    email character varying(255) NOT NULL,
    employment_status character varying(255),
    enabled boolean,
    firstname character varying(255) NOT NULL,
    gender character varying(255),
    joining_date date,
    lastname character varying(255) NOT NULL,
    marital_status character varying(255),
    middlename character varying(255),
    national_id character varying(255) NOT NULL,
    nationality character varying(255),
    phone_number character varying(255),
    religion character varying(255),
    title character varying(255) NOT NULL,
    type character varying(255),
    applicant_id bigint,
    department_id bigint,
    position_id bigint,
    section_id bigint,
    sub_department_id bigint,
    CONSTRAINT human_resource_employee_employment_status_check CHECK (((employment_status)::text = ANY ((ARRAY['NEW_APPLICANT'::character varying, 'PROCESSED_TO_INTERVIEW'::character varying, 'ACCEPTED'::character varying, 'DECLINED'::character varying, 'ONLEAVE'::character varying])::text[]))),
    CONSTRAINT human_resource_employee_gender_check CHECK (((gender)::text = ANY ((ARRAY['MALE'::character varying, 'FEMALE'::character varying, 'OTHER'::character varying])::text[]))),
    CONSTRAINT human_resource_employee_marital_status_check CHECK (((marital_status)::text = ANY ((ARRAY['SINGLE'::character varying, 'MARRIED'::character varying, 'SEPARATED'::character varying, 'DIVORCED'::character varying, 'WIDOWED'::character varying])::text[]))),
    CONSTRAINT human_resource_employee_title_check CHECK (((title)::text = ANY ((ARRAY['MR'::character varying, 'MS'::character varying, 'MRS'::character varying, 'MISS'::character varying, 'PROF'::character varying, 'DR'::character varying])::text[]))),
    CONSTRAINT human_resource_employee_type_check CHECK (((type)::text = ANY ((ARRAY['PERMENANT'::character varying, 'CONTRACT'::character varying, 'TEMPORARY'::character varying, 'INTERN'::character varying, 'GRADUATE_TRAINEE'::character varying])::text[])))
);


--
-- Name: human_resource_employee_bank; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_employee_bank (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    account_name character varying(255),
    account_number bigint NOT NULL,
    branch character varying(255),
    bank_id bigint,
    employee_id bigint
);


--
-- Name: human_resource_employee_bank_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_employee_bank_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_employee_bank_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_employee_bank_id_seq OWNED BY public.human_resource_employee_bank.id;


--
-- Name: human_resource_employee_dependant; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_employee_dependant (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    fullname character varying(255),
    gender character varying(255),
    national_id character varying(255),
    relationship character varying(255),
    employee_id bigint,
    CONSTRAINT human_resource_employee_dependant_gender_check CHECK (((gender)::text = ANY ((ARRAY['MALE'::character varying, 'FEMALE'::character varying, 'OTHER'::character varying])::text[])))
);


--
-- Name: human_resource_employee_dependant_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_employee_dependant_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_employee_dependant_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_employee_dependant_id_seq OWNED BY public.human_resource_employee_dependant.id;


--
-- Name: human_resource_employee_document; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_employee_document (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    description character varying(255),
    file character varying(255),
    name character varying(255),
    employee_id bigint
);


--
-- Name: human_resource_employee_document_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_employee_document_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_employee_document_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_employee_document_id_seq OWNED BY public.human_resource_employee_document.id;


--
-- Name: human_resource_employee_grade; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_employee_grade (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    grade character varying(255)
);


--
-- Name: human_resource_employee_grade_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_employee_grade_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_employee_grade_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_employee_grade_id_seq OWNED BY public.human_resource_employee_grade.id;


--
-- Name: human_resource_employee_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_employee_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_employee_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_employee_id_seq OWNED BY public.human_resource_employee.id;


--
-- Name: human_resource_employee_next_of_keen; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_employee_next_of_keen (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    address character varying(255),
    firstname character varying(255),
    gender character varying(255),
    lastname character varying(255),
    national_id character varying(255),
    phone_number character varying(255),
    employee_id bigint,
    CONSTRAINT human_resource_employee_next_of_keen_gender_check CHECK (((gender)::text = ANY ((ARRAY['MALE'::character varying, 'FEMALE'::character varying, 'OTHER'::character varying])::text[])))
);


--
-- Name: human_resource_employee_next_of_keen_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_employee_next_of_keen_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_employee_next_of_keen_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_employee_next_of_keen_id_seq OWNED BY public.human_resource_employee_next_of_keen.id;


--
-- Name: human_resource_engagement_analysis_result; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_engagement_analysis_result (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    overall_sentiment character varying(255),
    recommendations text,
    sentiment_score double precision CONSTRAINT human_resource_engagement_analysis_res_sentiment_score_not_null NOT NULL,
    summary text,
    survey_id bigint
);


--
-- Name: human_resource_engagement_analysis_result_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_engagement_analysis_result_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_engagement_analysis_result_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_engagement_analysis_result_id_seq OWNED BY public.human_resource_engagement_analysis_result.id;


--
-- Name: human_resource_engagement_answer_category; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_engagement_answer_category (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    category character varying(255)
);


--
-- Name: human_resource_engagement_answer_category_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_engagement_answer_category_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_engagement_answer_category_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_engagement_answer_category_id_seq OWNED BY public.human_resource_engagement_answer_category.id;


--
-- Name: human_resource_engagement_answer_category_option; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_engagement_answer_category_option (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    option character varying(255),
    weight integer CONSTRAINT human_resource_engagement_answer_category_optio_weight_not_null NOT NULL,
    answer_category_id bigint
);


--
-- Name: human_resource_engagement_answer_category_option_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_engagement_answer_category_option_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_engagement_answer_category_option_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_engagement_answer_category_option_id_seq OWNED BY public.human_resource_engagement_answer_category_option.id;


--
-- Name: human_resource_engagement_question; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_engagement_question (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    is_required boolean NOT NULL,
    question text,
    type character varying(255),
    answer_category_id bigint,
    section_id bigint,
    CONSTRAINT human_resource_engagement_question_type_check CHECK (((type)::text = ANY ((ARRAY['MultipleChoice'::character varying, 'CheckBox'::character varying, 'StarRating'::character varying, 'BestWorstScale'::character varying, 'File'::character varying, 'SingleTextbox'::character varying, 'CommentBox'::character varying, 'MatrixOfDropdownMenus'::character varying, 'Dropdown'::character varying, 'MatrixRatingScale'::character varying, 'Ranking'::character varying, 'Slider'::character varying, 'SliderMultipleTextboxes'::character varying, 'DateTime'::character varying])::text[])))
);


--
-- Name: human_resource_engagement_question_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_engagement_question_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_engagement_question_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_engagement_question_id_seq OWNED BY public.human_resource_engagement_question.id;


--
-- Name: human_resource_engagement_section; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_engagement_section (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    name character varying(255)
);


--
-- Name: human_resource_engagement_section_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_engagement_section_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_engagement_section_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_engagement_section_id_seq OWNED BY public.human_resource_engagement_section.id;


--
-- Name: human_resource_engagement_survey; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_engagement_survey (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    description text,
    end_date timestamp(6) without time zone,
    start_date timestamp(6) without time zone,
    status boolean NOT NULL,
    title character varying(255),
    type character varying(255),
    CONSTRAINT human_resource_engagement_survey_type_check CHECK (((type)::text = ANY ((ARRAY['SectionBasedSurvey'::character varying, 'ExploratorySurvey'::character varying])::text[])))
);


--
-- Name: human_resource_engagement_survey_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_engagement_survey_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_engagement_survey_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_engagement_survey_id_seq OWNED BY public.human_resource_engagement_survey.id;


--
-- Name: human_resource_engagement_survey_response; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_engagement_survey_response (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    completion_percentage double precision,
    respondent_id character varying(255),
    survey_id bigint
);


--
-- Name: human_resource_engagement_survey_response_answer; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_engagement_survey_response_answer (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    answer_text text,
    question_id bigint,
    survey_response_id bigint
);


--
-- Name: human_resource_engagement_survey_response_answer_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_engagement_survey_response_answer_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_engagement_survey_response_answer_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_engagement_survey_response_answer_id_seq OWNED BY public.human_resource_engagement_survey_response_answer.id;


--
-- Name: human_resource_engagement_survey_response_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_engagement_survey_response_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_engagement_survey_response_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_engagement_survey_response_id_seq OWNED BY public.human_resource_engagement_survey_response.id;


--
-- Name: human_resource_leave_accrual; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_leave_accrual (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    accrual_date date NOT NULL,
    accrual_days double precision NOT NULL,
    employee_id bigint
);


--
-- Name: human_resource_leave_accrual_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_leave_accrual_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_leave_accrual_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_leave_accrual_id_seq OWNED BY public.human_resource_leave_accrual.id;


--
-- Name: human_resource_leave_application; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_leave_application (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    end_date date NOT NULL,
    reason character varying(255),
    start_date date NOT NULL,
    status character varying(255),
    employee_id bigint,
    leave_type_id bigint,
    stage_id bigint,
    CONSTRAINT human_resource_leave_application_status_check CHECK (((status)::text = ANY ((ARRAY['PENDING'::character varying, 'APPROVED'::character varying, 'REJECTED'::character varying])::text[])))
);


--
-- Name: human_resource_leave_application_approval_stage_histories; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_leave_application_approval_stage_histories (
    human_resource_leave_application_id bigint CONSTRAINT human_resource_leave_applic_human_resource_leave_appli_not_null NOT NULL,
    approval_stage_histories_id bigint CONSTRAINT human_resource_leave_applic_approval_stage_histories_i_not_null NOT NULL
);


--
-- Name: human_resource_leave_application_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_leave_application_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_leave_application_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_leave_application_id_seq OWNED BY public.human_resource_leave_application.id;


--
-- Name: human_resource_leave_approval_stage; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_leave_approval_stage (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    name character varying(255),
    priority integer NOT NULL
);


--
-- Name: human_resource_leave_approval_stage_history; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_leave_approval_stage_history (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    comment character varying(255),
    outcome character varying(255),
    leave_application_id bigint,
    leave_approval_stage_id bigint,
    leave_type_id bigint,
    stage_approver_id bigint,
    CONSTRAINT human_resource_leave_approval_stage_history_outcome_check CHECK (((outcome)::text = ANY ((ARRAY['PENDING'::character varying, 'APPROVED'::character varying, 'REJECTED'::character varying, 'RETURNED'::character varying])::text[])))
);


--
-- Name: human_resource_leave_approval_stage_history_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_leave_approval_stage_history_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_leave_approval_stage_history_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_leave_approval_stage_history_id_seq OWNED BY public.human_resource_leave_approval_stage_history.id;


--
-- Name: human_resource_leave_approval_stage_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_leave_approval_stage_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_leave_approval_stage_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_leave_approval_stage_id_seq OWNED BY public.human_resource_leave_approval_stage.id;


--
-- Name: human_resource_leave_attachment_type; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_leave_attachment_type (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    document_name character varying(255),
    required boolean
);


--
-- Name: human_resource_leave_attachment_type_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_leave_attachment_type_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_leave_attachment_type_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_leave_attachment_type_id_seq OWNED BY public.human_resource_leave_attachment_type.id;


--
-- Name: human_resource_leave_balance; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_leave_balance (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    balance integer,
    employee_id bigint,
    leave_type_id bigint
);


--
-- Name: human_resource_leave_balance_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_leave_balance_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_leave_balance_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_leave_balance_id_seq OWNED BY public.human_resource_leave_balance.id;


--
-- Name: human_resource_leave_calendar; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_leave_calendar (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    leave_date date NOT NULL,
    leave_type_id bigint NOT NULL
);


--
-- Name: human_resource_leave_calendar_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_leave_calendar_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_leave_calendar_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_leave_calendar_id_seq OWNED BY public.human_resource_leave_calendar.id;


--
-- Name: human_resource_leave_carry_over; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_leave_carry_over (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    carry_over_amount integer,
    carry_over_date date,
    employee_id bigint,
    leave_type_id bigint
);


--
-- Name: human_resource_leave_carry_over_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_leave_carry_over_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_leave_carry_over_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_leave_carry_over_id_seq OWNED BY public.human_resource_leave_carry_over.id;


--
-- Name: human_resource_leave_extension; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_leave_extension (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    extension_days integer,
    reason character varying(255),
    supporting_documentation character varying(255),
    original_leave_id bigint
);


--
-- Name: human_resource_leave_extension_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_leave_extension_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_leave_extension_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_leave_extension_id_seq OWNED BY public.human_resource_leave_extension.id;


--
-- Name: human_resource_leave_ledger; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_leave_ledger (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    credit double precision,
    debit double precision,
    notes text,
    reference character varying(255),
    running_balance double precision,
    transaction_date date NOT NULL,
    transaction_type character varying(255),
    employee_id bigint,
    leave_type_id bigint
);


--
-- Name: human_resource_leave_ledger_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_leave_ledger_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_leave_ledger_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_leave_ledger_id_seq OWNED BY public.human_resource_leave_ledger.id;


--
-- Name: human_resource_leave_stage_approver; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_leave_stage_approver (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    approver_id bigint,
    stage_id bigint
);


--
-- Name: human_resource_leave_stage_approver_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_leave_stage_approver_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_leave_stage_approver_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_leave_stage_approver_id_seq OWNED BY public.human_resource_leave_stage_approver.id;


--
-- Name: human_resource_leave_type; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_leave_type (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    accrual_rate double precision,
    carryover_allowed boolean,
    description character varying(255),
    duration integer,
    eligibility_criteria character varying(255),
    is_paid boolean,
    is_recurring boolean,
    maximum_accumulation integer,
    name character varying(255),
    usage_restrictions character varying(255)
);


--
-- Name: human_resource_leave_type_applicant_stage; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_leave_type_applicant_stage (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    application_id bigint,
    leave_id bigint,
    stage_id bigint
);


--
-- Name: human_resource_leave_type_applicant_stage_history; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_leave_type_applicant_stage_history (
    human_resource_leave_type_applicant_stage_id bigint CONSTRAINT human_resource_leave_type_a_human_resource_leave_type__not_null NOT NULL,
    history_id bigint CONSTRAINT human_resource_leave_type_applicant_stage_h_history_id_not_null NOT NULL
);


--
-- Name: human_resource_leave_type_applicant_stage_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_leave_type_applicant_stage_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_leave_type_applicant_stage_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_leave_type_applicant_stage_id_seq OWNED BY public.human_resource_leave_type_applicant_stage.id;


--
-- Name: human_resource_leave_type_documentation_requirements; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_leave_type_documentation_requirements (
    human_resource_leave_type_id bigint CONSTRAINT human_resource_leave_type_d_human_resource_leave_type__not_null NOT NULL,
    documentation_requirements_id bigint CONSTRAINT human_resource_leave_type_d_documentation_requirements_not_null NOT NULL
);


--
-- Name: human_resource_leave_type_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_leave_type_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_leave_type_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_leave_type_id_seq OWNED BY public.human_resource_leave_type.id;


--
-- Name: human_resource_payroll; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_payroll (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    payroll_date date,
    status character varying(255),
    pay_period_id bigint,
    CONSTRAINT human_resource_payroll_status_check CHECK (((status)::text = ANY ((ARRAY['PENDING'::character varying, 'PROCESSING'::character varying, 'COMPLETED'::character varying, 'CANCELLED'::character varying])::text[])))
);


--
-- Name: human_resource_payroll_contribution; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_payroll_contribution (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    company_amount double precision,
    employee_amount double precision,
    end_date date,
    is_recurring boolean,
    start_date date,
    employee_id bigint,
    pay_component_id bigint NOT NULL
);


--
-- Name: human_resource_payroll_contribution_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_payroll_contribution_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_payroll_contribution_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_payroll_contribution_id_seq OWNED BY public.human_resource_payroll_contribution.id;


--
-- Name: human_resource_payroll_deduction; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_payroll_deduction (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    amount double precision,
    end_date date,
    is_recurring boolean,
    start_date date,
    employee_id bigint,
    pay_component_id bigint NOT NULL
);


--
-- Name: human_resource_payroll_deduction_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_payroll_deduction_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_payroll_deduction_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_payroll_deduction_id_seq OWNED BY public.human_resource_payroll_deduction.id;


--
-- Name: human_resource_payroll_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_payroll_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_payroll_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_payroll_id_seq OWNED BY public.human_resource_payroll.id;


--
-- Name: human_resource_payroll_item; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_payroll_item (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    amount double precision,
    is_taxable boolean,
    quantity double precision,
    employee_id bigint,
    pay_component_id bigint,
    payslip_id bigint NOT NULL
);


--
-- Name: human_resource_payroll_item_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_payroll_item_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_payroll_item_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_payroll_item_id_seq OWNED BY public.human_resource_payroll_item.id;


--
-- Name: human_resource_payroll_pay_component; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_payroll_pay_component (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    calculation_type character varying(255),
    calculation_value double precision,
    component_type character varying(255) NOT NULL,
    description character varying(255),
    is_active boolean,
    is_pre_tax boolean,
    is_recurring boolean,
    name character varying(255),
    processing_order integer,
    system_identifier character varying(255),
    CONSTRAINT human_resource_payroll_pay_component_calculation_type_check CHECK (((calculation_type)::text = ANY ((ARRAY['FLAT_AMOUNT'::character varying, 'HOURLY_RATE'::character varying, 'HOURLY_RATE_MULTIPLIER'::character varying, 'PERCENTAGE_OF_GROSS'::character varying, 'TAX_BRACKET_LOOKUP'::character varying, 'PRORATED_SALARY'::character varying])::text[]))),
    CONSTRAINT human_resource_payroll_pay_component_component_type_check CHECK (((component_type)::text = ANY ((ARRAY['BASE_SALARY'::character varying, 'INCOME_TAX'::character varying, 'SOCIAL_SECURITY_TAX'::character varying, 'MEDICARE_TAX'::character varying, 'GENERIC_EARNING'::character varying, 'GENERIC_PRE_TAX_DEDUCTION'::character varying, 'GENERIC_POST_TAX_DEDUCTION'::character varying, 'GENERIC_CONTRIBUTION'::character varying, 'OVERTIME_PAY'::character varying, 'BONUS'::character varying, 'COMMISSION'::character varying, 'HAZARD_PAY'::character varying, 'HEALTH_INSURANCE'::character varying, 'RETIREMENT_PLAN_CONTRIBUTION'::character varying, 'UNION_DUES'::character varying, 'CHILD_SUPPORT'::character varying, 'LOAN_REPAYMENT'::character varying, 'GIFT_CARD'::character varying, 'REIMBURSEMENT'::character varying, 'ALLOWANCE'::character varying])::text[]))),
    CONSTRAINT human_resource_payroll_pay_component_system_identifier_check CHECK (((system_identifier)::text = ANY ((ARRAY['BASE_SALARY'::character varying, 'INCOME_TAX'::character varying, 'SOCIAL_SECURITY_TAX'::character varying, 'MEDICARE_TAX'::character varying, 'GENERIC_EARNING'::character varying, 'GENERIC_PRE_TAX_DEDUCTION'::character varying, 'GENERIC_POST_TAX_DEDUCTION'::character varying, 'GENERIC_CONTRIBUTION'::character varying, 'OVERTIME_PAY'::character varying, 'BONUS'::character varying, 'COMMISSION'::character varying, 'HAZARD_PAY'::character varying, 'HEALTH_INSURANCE'::character varying, 'RETIREMENT_PLAN_CONTRIBUTION'::character varying, 'UNION_DUES'::character varying, 'CHILD_SUPPORT'::character varying, 'LOAN_REPAYMENT'::character varying, 'GIFT_CARD'::character varying, 'REIMBURSEMENT'::character varying, 'ALLOWANCE'::character varying])::text[])))
);


--
-- Name: human_resource_payroll_pay_component_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_payroll_pay_component_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_payroll_pay_component_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_payroll_pay_component_id_seq OWNED BY public.human_resource_payroll_pay_component.id;


--
-- Name: human_resource_payroll_pay_grade; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_payroll_pay_grade (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    maximum_salary double precision,
    minimum_salary double precision,
    pay_grade_name_id bigint
);


--
-- Name: human_resource_payroll_pay_grade_designations; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_payroll_pay_grade_designations (
    human_resource_payroll_pay_grade_id bigint CONSTRAINT human_resource_payroll_pay__human_resource_payroll_pay_not_null NOT NULL,
    designations_id bigint CONSTRAINT human_resource_payroll_pay_grade_desig_designations_id_not_null NOT NULL
);


--
-- Name: human_resource_payroll_pay_grade_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_payroll_pay_grade_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_payroll_pay_grade_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_payroll_pay_grade_id_seq OWNED BY public.human_resource_payroll_pay_grade.id;


--
-- Name: human_resource_payroll_pay_period; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_payroll_pay_period (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    end_date date,
    pay_date date,
    period_type character varying(255),
    start_date date,
    CONSTRAINT human_resource_payroll_pay_period_period_type_check CHECK (((period_type)::text = ANY ((ARRAY['SECONDLY'::character varying, 'MINUTELY'::character varying, 'HOURLY'::character varying, 'DAILY'::character varying, 'WEEKLY'::character varying, 'BI_WEEKLY'::character varying, 'MONTHLY'::character varying, 'QUARTERTLY'::character varying, 'SEMI_ANNUALLY'::character varying, 'ANNUALLY'::character varying])::text[])))
);


--
-- Name: human_resource_payroll_pay_period_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_payroll_pay_period_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_payroll_pay_period_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_payroll_pay_period_id_seq OWNED BY public.human_resource_payroll_pay_period.id;


--
-- Name: human_resource_payroll_pay_rate; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_payroll_pay_rate (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    effective_date date,
    is_active boolean,
    pay_rate double precision,
    pay_type character varying(255),
    pay_period_id bigint,
    system_currency_id bigint,
    CONSTRAINT human_resource_payroll_pay_rate_pay_type_check CHECK (((pay_type)::text = ANY ((ARRAY['HOURLY'::character varying, 'SALARY'::character varying, 'COMMISSION'::character varying, 'BONUS'::character varying, 'OVERTIME'::character varying, 'PIECE_RATE'::character varying, 'CONTRACTOR'::character varying, 'RETAINER'::character varying, 'TIPS'::character varying])::text[])))
);


--
-- Name: human_resource_payroll_pay_rate_employee; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_payroll_pay_rate_employee (
    human_resource_payroll_pay_rate_id bigint CONSTRAINT human_resource_payroll_pay_human_resource_payroll_pay_not_null1 NOT NULL,
    employee_id bigint NOT NULL
);


--
-- Name: human_resource_payroll_pay_rate_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_payroll_pay_rate_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_payroll_pay_rate_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_payroll_pay_rate_id_seq OWNED BY public.human_resource_payroll_pay_rate.id;


--
-- Name: human_resource_payroll_payslip; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_payroll_payslip (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    gross_earnings double precision,
    net_pay double precision,
    post_tax_deductions double precision,
    pre_tax_deductions double precision,
    tax_amount double precision,
    taxable_income double precision,
    total_contributions double precision,
    employee_id bigint NOT NULL,
    payroll_id bigint NOT NULL
);


--
-- Name: human_resource_payroll_payslip_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_payroll_payslip_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_payroll_payslip_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_payroll_payslip_id_seq OWNED BY public.human_resource_payroll_payslip.id;


--
-- Name: human_resource_payroll_tax_bracket; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_payroll_tax_bracket (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    maximum_income double precision,
    minimum_income double precision,
    tax_rate double precision,
    tax_type character varying(255)
);


--
-- Name: human_resource_payroll_tax_bracket_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_payroll_tax_bracket_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_payroll_tax_bracket_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_payroll_tax_bracket_id_seq OWNED BY public.human_resource_payroll_tax_bracket.id;


--
-- Name: human_resource_payroll_time_off; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_payroll_time_off (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    duration double precision,
    end_date date,
    start_date date,
    status character varying(255),
    employee_id bigint,
    time_off_type_id bigint
);


--
-- Name: human_resource_payroll_time_off_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_payroll_time_off_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_payroll_time_off_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_payroll_time_off_id_seq OWNED BY public.human_resource_payroll_time_off.id;


--
-- Name: human_resource_payroll_time_off_type; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_payroll_time_off_type (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    description character varying(255),
    name character varying(255)
);


--
-- Name: human_resource_payroll_time_off_type_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_payroll_time_off_type_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_payroll_time_off_type_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_payroll_time_off_type_id_seq OWNED BY public.human_resource_payroll_time_off_type.id;


--
-- Name: human_resource_section; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_section (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    code character varying(255) NOT NULL,
    description character varying(255) NOT NULL,
    name character varying(255) NOT NULL,
    section_head_id bigint,
    sub_department_id bigint
);


--
-- Name: human_resource_section_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_section_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_section_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_section_id_seq OWNED BY public.human_resource_section.id;


--
-- Name: human_resource_sub_department; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_sub_department (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    code character varying(255) NOT NULL,
    description character varying(255),
    name character varying(255) NOT NULL,
    department_id bigint,
    sub_department_head_id bigint
);


--
-- Name: human_resource_sub_department_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_sub_department_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_sub_department_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_sub_department_id_seq OWNED BY public.human_resource_sub_department.id;


--
-- Name: human_resource_time_management; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_time_management (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    location character varying(255),
    employee_id bigint
);


--
-- Name: human_resource_time_management_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_time_management_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_time_management_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_time_management_id_seq OWNED BY public.human_resource_time_management.id;


--
-- Name: human_resource_time_tracking; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.human_resource_time_tracking (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    hours_worked double precision,
    employee_id bigint
);


--
-- Name: human_resource_time_tracking_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.human_resource_time_tracking_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: human_resource_time_tracking_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.human_resource_time_tracking_id_seq OWNED BY public.human_resource_time_tracking.id;


--
-- Name: institute; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.institute (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    email character varying(255),
    moto character varying(255) NOT NULL,
    name character varying(255) NOT NULL,
    telephone character varying(255),
    type character varying(255),
    vision character varying(255) NOT NULL,
    CONSTRAINT institute_type_check CHECK (((type)::text = ANY ((ARRAY['PRIMARY_LEVEL'::character varying, 'SECONDARY_LEVEL'::character varying, 'TERTIARY_LEVEL'::character varying])::text[])))
);


--
-- Name: institute_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.institute_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: institute_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.institute_id_seq OWNED BY public.institute.id;


--
-- Name: internal_audit; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.internal_audit (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    action character varying(255),
    employee_name character varying(255),
    module character varying(255),
    new_data character varying(255),
    old_data character varying(255),
    url character varying(255)
);


--
-- Name: internal_audit_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.internal_audit_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: internal_audit_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.internal_audit_id_seq OWNED BY public.internal_audit.id;


--
-- Name: inventory_customer; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.inventory_customer (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    billing_address character varying(255),
    contact_number character varying(255),
    contact_person character varying(255),
    customer_code character varying(255),
    customer_name character varying(255),
    email_address character varying(255),
    shipping_address character varying(255)
);


--
-- Name: inventory_customer_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.inventory_customer_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: inventory_customer_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.inventory_customer_id_seq OWNED BY public.inventory_customer.id;


--
-- Name: inventory_product; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.inventory_product (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    cost_price double precision,
    description character varying(255),
    item_code character varying(255),
    item_name character varying(255),
    reorder_level integer
);


--
-- Name: inventory_product_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.inventory_product_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: inventory_product_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.inventory_product_id_seq OWNED BY public.inventory_product.id;


--
-- Name: inventory_purchase_order; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.inventory_purchase_order (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    expected_delivery_date date,
    order_date date,
    purchase_order_number character varying(255),
    status character varying(255),
    supplier_code character varying(255),
    supplier_name character varying(255)
);


--
-- Name: inventory_purchase_order_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.inventory_purchase_order_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: inventory_purchase_order_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.inventory_purchase_order_id_seq OWNED BY public.inventory_purchase_order.id;


--
-- Name: inventory_purchase_order_ordered_items; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.inventory_purchase_order_ordered_items (
    inventory_purchase_order_id bigint CONSTRAINT inventory_purchase_order_or_inventory_purchase_order_i_not_null NOT NULL,
    ordered_items_id bigint CONSTRAINT inventory_purchase_order_ordered_item_ordered_items_id_not_null NOT NULL
);


--
-- Name: inventory_sales_order; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.inventory_sales_order (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    expected_shipping_date date,
    order_date date,
    sales_order_number character varying(255),
    status character varying(255),
    customer_id bigint,
    CONSTRAINT inventory_sales_order_status_check CHECK (((status)::text = ANY ((ARRAY['PENNDING'::character varying, 'DELIVERD'::character varying, 'CANCELLED'::character varying])::text[])))
);


--
-- Name: inventory_sales_order_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.inventory_sales_order_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: inventory_sales_order_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.inventory_sales_order_id_seq OWNED BY public.inventory_sales_order.id;


--
-- Name: inventory_sales_order_ordered_items; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.inventory_sales_order_ordered_items (
    inventory_sales_order_id bigint CONSTRAINT inventory_sales_order_ordered_inventory_sales_order_id_not_null NOT NULL,
    ordered_items_id bigint NOT NULL
);


--
-- Name: inventory_stock_adjustment; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.inventory_stock_adjustment (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    adjustment_type character varying(255),
    quantity_adjustment integer,
    reason character varying(255),
    product_id bigint,
    warehouse_id bigint,
    CONSTRAINT inventory_stock_adjustment_adjustment_type_check CHECK (((adjustment_type)::text = ANY ((ARRAY['INCREASE'::character varying, 'DECREASE'::character varying])::text[])))
);


--
-- Name: inventory_stock_adjustment_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.inventory_stock_adjustment_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: inventory_stock_adjustment_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.inventory_stock_adjustment_id_seq OWNED BY public.inventory_stock_adjustment.id;


--
-- Name: inventory_stock_count; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.inventory_stock_count (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    count_date date,
    discrepancy integer,
    physical_count_quantity integer,
    system_count_quantity integer,
    product_id bigint,
    warehouse_id bigint
);


--
-- Name: inventory_stock_count_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.inventory_stock_count_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: inventory_stock_count_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.inventory_stock_count_id_seq OWNED BY public.inventory_stock_count.id;


--
-- Name: inventory_transaction; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.inventory_transaction (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    cost_price double precision,
    quantity integer,
    total_value double precision,
    transaction_type character varying(255),
    dest_warehouse_id bigint,
    product_id bigint,
    purchase_order_reference_id bigint,
    sales_order_reference_id bigint,
    warehouse_id bigint,
    CONSTRAINT inventory_transaction_transaction_type_check CHECK (((transaction_type)::text = ANY ((ARRAY['PURCHASE'::character varying, 'SALE'::character varying, 'ADJUSTMENT'::character varying, 'TRANSFER'::character varying])::text[])))
);


--
-- Name: inventory_transaction_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.inventory_transaction_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: inventory_transaction_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.inventory_transaction_id_seq OWNED BY public.inventory_transaction.id;


--
-- Name: inventory_valuation; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.inventory_valuation (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    cost_price double precision,
    item_description character varying(255),
    quantity_on_hand integer,
    total_value double precision,
    product_id bigint
);


--
-- Name: inventory_valuation_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.inventory_valuation_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: inventory_valuation_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.inventory_valuation_id_seq OWNED BY public.inventory_valuation.id;


--
-- Name: inventory_warehouse; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.inventory_warehouse (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    code character varying(255),
    location character varying(255),
    name character varying(255)
);


--
-- Name: inventory_warehouse_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.inventory_warehouse_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: inventory_warehouse_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.inventory_warehouse_id_seq OWNED BY public.inventory_warehouse.id;


--
-- Name: library_author; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.library_author (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    biography character varying(255),
    name character varying(255) NOT NULL
);


--
-- Name: library_author_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.library_author_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: library_author_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.library_author_id_seq OWNED BY public.library_author.id;


--
-- Name: library_book; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.library_book (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    available_copies integer NOT NULL,
    description character varying(255),
    isbn character varying(255) NOT NULL,
    publication_year integer,
    publisher character varying(255),
    title character varying(255) NOT NULL
);


--
-- Name: library_book_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.library_book_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: library_book_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.library_book_id_seq OWNED BY public.library_book.id;


--
-- Name: library_book_reviews; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.library_book_reviews (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    comment oid,
    rating integer NOT NULL,
    review_date timestamp(6) without time zone,
    book_id bigint NOT NULL,
    user_id bigint NOT NULL
);


--
-- Name: library_book_reviews_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.library_book_reviews_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: library_book_reviews_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.library_book_reviews_id_seq OWNED BY public.library_book_reviews.id;


--
-- Name: library_borrowing_record; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.library_borrowing_record (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    borrow_date date NOT NULL,
    due_date date NOT NULL,
    return_date date,
    status character varying(255),
    book_id bigint NOT NULL,
    user_id bigint NOT NULL,
    CONSTRAINT library_borrowing_record_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'RETURNED'::character varying, 'OVERDUE'::character varying])::text[])))
);


--
-- Name: library_borrowing_record_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.library_borrowing_record_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: library_borrowing_record_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.library_borrowing_record_id_seq OWNED BY public.library_borrowing_record.id;


--
-- Name: library_category; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.library_category (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    name character varying(255) NOT NULL
);


--
-- Name: library_category_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.library_category_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: library_category_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.library_category_id_seq OWNED BY public.library_category.id;


--
-- Name: library_fine; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.library_fine (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    amount numeric(38,2) NOT NULL,
    issue_date date NOT NULL,
    payment_date date,
    status character varying(255),
    borrowing_record_id bigint NOT NULL,
    CONSTRAINT library_fine_status_check CHECK (((status)::text = ANY ((ARRAY['UNPAID'::character varying, 'PAID'::character varying])::text[])))
);


--
-- Name: library_fine_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.library_fine_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: library_fine_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.library_fine_id_seq OWNED BY public.library_fine.id;


--
-- Name: library_reservation; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.library_reservation (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    reservation_date timestamp(6) without time zone,
    status character varying(255),
    book_id bigint,
    user_id bigint,
    CONSTRAINT library_reservation_status_check CHECK (((status)::text = ANY ((ARRAY['PENDING'::character varying, 'APPROVED'::character varying, 'REJECTED'::character varying, 'CANCELLED'::character varying, 'COMPLETED'::character varying])::text[])))
);


--
-- Name: library_reservation_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.library_reservation_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: library_reservation_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.library_reservation_id_seq OWNED BY public.library_reservation.id;


--
-- Name: meeting_attendees; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.meeting_attendees (
    meeting_id bigint NOT NULL,
    user_id bigint NOT NULL
);


--
-- Name: payment_method; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.payment_method (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    description character varying(255),
    name character varying(255),
    system_currency_id bigint
);


--
-- Name: payment_method_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.payment_method_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: payment_method_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.payment_method_id_seq OWNED BY public.payment_method.id;


--
-- Name: projects_budget; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.projects_budget (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    budget numeric(38,2),
    project_id bigint
);


--
-- Name: projects_budget_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.projects_budget_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: projects_budget_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.projects_budget_id_seq OWNED BY public.projects_budget.id;


--
-- Name: projects_details; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.projects_details (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    code character varying(255) NOT NULL,
    deliverables character varying(255),
    description character varying(255),
    end_date date,
    name character varying(255) NOT NULL,
    start_date date,
    project_manager_id bigint
);


--
-- Name: projects_details_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.projects_details_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: projects_details_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.projects_details_id_seq OWNED BY public.projects_details.id;


--
-- Name: projects_issues; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.projects_issues (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    project_id bigint
);


--
-- Name: projects_issues_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.projects_issues_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: projects_issues_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.projects_issues_id_seq OWNED BY public.projects_issues.id;


--
-- Name: projects_issues_issue; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.projects_issues_issue (
    projects_issues_id bigint NOT NULL,
    issue character varying(255)
);


--
-- Name: projects_milestones; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.projects_milestones (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    project_id bigint
);


--
-- Name: projects_milestones_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.projects_milestones_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: projects_milestones_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.projects_milestones_id_seq OWNED BY public.projects_milestones.id;


--
-- Name: projects_milestones_milestones; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.projects_milestones_milestones (
    projects_milestones_id bigint NOT NULL,
    milestones character varying(255)
);


--
-- Name: recruitment_applicant_approval_stage; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.recruitment_applicant_approval_stage (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    name character varying(255),
    priority integer NOT NULL
);


--
-- Name: recruitment_applicant_approval_stage_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.recruitment_applicant_approval_stage_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: recruitment_applicant_approval_stage_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.recruitment_applicant_approval_stage_id_seq OWNED BY public.recruitment_applicant_approval_stage.id;


--
-- Name: recruitment_applicant_certificates; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.recruitment_applicant_certificates (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    certificate character varying(255) NOT NULL,
    name character varying(255) NOT NULL,
    verified boolean DEFAULT false NOT NULL,
    applicant_id bigint
);


--
-- Name: recruitment_applicant_certificates_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.recruitment_applicant_certificates_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: recruitment_applicant_certificates_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.recruitment_applicant_certificates_id_seq OWNED BY public.recruitment_applicant_certificates.id;


--
-- Name: recruitment_applicant_detail; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.recruitment_applicant_detail (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    address character varying(255),
    ai_score double precision,
    date_of_birth date NOT NULL,
    email character varying(255),
    employment_status character varying(255),
    firstname character varying(255) NOT NULL,
    gender character varying(255),
    interview_status character varying(255),
    lastname character varying(255) NOT NULL,
    marital_status character varying(255),
    middlename character varying(255),
    national_id character varying(255),
    nationality character varying(255) NOT NULL,
    phone_number character varying(255) NOT NULL,
    resume character varying(255),
    title character varying(255) NOT NULL,
    CONSTRAINT recruitment_applicant_detail_employment_status_check CHECK (((employment_status)::text = ANY ((ARRAY['NEW_APPLICANT'::character varying, 'PROCESSED_TO_INTERVIEW'::character varying, 'ACCEPTED'::character varying, 'DECLINED'::character varying, 'ONLEAVE'::character varying])::text[]))),
    CONSTRAINT recruitment_applicant_detail_gender_check CHECK (((gender)::text = ANY ((ARRAY['MALE'::character varying, 'FEMALE'::character varying, 'OTHER'::character varying])::text[]))),
    CONSTRAINT recruitment_applicant_detail_marital_status_check CHECK (((marital_status)::text = ANY ((ARRAY['SINGLE'::character varying, 'MARRIED'::character varying, 'SEPARATED'::character varying, 'DIVORCED'::character varying, 'WIDOWED'::character varying])::text[]))),
    CONSTRAINT recruitment_applicant_detail_title_check CHECK (((title)::text = ANY ((ARRAY['MR'::character varying, 'MS'::character varying, 'MRS'::character varying, 'MISS'::character varying, 'PROF'::character varying, 'DR'::character varying])::text[])))
);


--
-- Name: recruitment_applicant_detail_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.recruitment_applicant_detail_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: recruitment_applicant_detail_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.recruitment_applicant_detail_id_seq OWNED BY public.recruitment_applicant_detail.id;


--
-- Name: recruitment_applicant_detail_vacancies; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.recruitment_applicant_detail_vacancies (
    recruitment_applicant_detail_id bigint CONSTRAINT recruitment_applicant_detai_recruitment_applicant_deta_not_null NOT NULL,
    vacancies_id bigint NOT NULL
);


--
-- Name: recruitment_applicant_education; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.recruitment_applicant_education (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    level character varying(255) NOT NULL,
    school character varying(255) NOT NULL,
    applicant_id bigint,
    CONSTRAINT recruitment_applicant_education_level_check CHECK (((level)::text = ANY ((ARRAY['PRIMARY'::character varying, 'SECONDARY'::character varying, 'DIPLOMA'::character varying, 'DEGREE'::character varying, 'MASTERS'::character varying, 'PHD'::character varying, 'OTHER'::character varying])::text[])))
);


--
-- Name: recruitment_applicant_education_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.recruitment_applicant_education_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: recruitment_applicant_education_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.recruitment_applicant_education_id_seq OWNED BY public.recruitment_applicant_education.id;


--
-- Name: recruitment_applicant_experience; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.recruitment_applicant_experience (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    company character varying(255) NOT NULL,
    current boolean,
    duties character varying(255) NOT NULL,
    end_date date,
    start_date date,
    title character varying(255) NOT NULL,
    applicant_id bigint
);


--
-- Name: recruitment_applicant_experience_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.recruitment_applicant_experience_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: recruitment_applicant_experience_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.recruitment_applicant_experience_id_seq OWNED BY public.recruitment_applicant_experience.id;


--
-- Name: recruitment_applicant_interview; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.recruitment_applicant_interview (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    appearance_score integer NOT NULL,
    confidence_score integer NOT NULL,
    knowledge_score integer NOT NULL,
    notes character varying(255) NOT NULL,
    personality_score integer NOT NULL,
    priority character varying(255),
    applicant_id bigint,
    employee_id bigint,
    vacant_id bigint,
    CONSTRAINT recruitment_applicant_interview_priority_check CHECK (((priority)::text = ANY ((ARRAY['HIGHEST'::character varying, 'INTERMEDIATE'::character varying, 'LOWEST'::character varying])::text[])))
);


--
-- Name: recruitment_applicant_interview_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.recruitment_applicant_interview_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: recruitment_applicant_interview_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.recruitment_applicant_interview_id_seq OWNED BY public.recruitment_applicant_interview.id;


--
-- Name: recruitment_applicant_job_vacant_stage; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.recruitment_applicant_job_vacant_stage (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    applicant_detail_id bigint,
    stage_id bigint,
    vacant_id bigint
);


--
-- Name: recruitment_applicant_job_vacant_stage_history; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.recruitment_applicant_job_vacant_stage_history (
    recruitment_applicant_job_vacant_stage_id bigint CONSTRAINT recruitment_applicant_job_v_recruitment_applicant_job__not_null NOT NULL,
    history_id bigint CONSTRAINT recruitment_applicant_job_vacant_stage_hist_history_id_not_null NOT NULL
);


--
-- Name: recruitment_applicant_job_vacant_stage_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.recruitment_applicant_job_vacant_stage_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: recruitment_applicant_job_vacant_stage_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.recruitment_applicant_job_vacant_stage_id_seq OWNED BY public.recruitment_applicant_job_vacant_stage.id;


--
-- Name: recruitment_applicant_skill; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.recruitment_applicant_skill (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    skill character varying(255) NOT NULL,
    years integer NOT NULL,
    applicant_id bigint
);


--
-- Name: recruitment_applicant_skill_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.recruitment_applicant_skill_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: recruitment_applicant_skill_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.recruitment_applicant_skill_id_seq OWNED BY public.recruitment_applicant_skill.id;


--
-- Name: recruitment_applicant_stage_approver; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.recruitment_applicant_stage_approver (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    approver_id bigint,
    stage_id bigint
);


--
-- Name: recruitment_applicant_stage_approver_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.recruitment_applicant_stage_approver_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: recruitment_applicant_stage_approver_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.recruitment_applicant_stage_approver_id_seq OWNED BY public.recruitment_applicant_stage_approver.id;


--
-- Name: recruitment_approval_stage_history; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.recruitment_approval_stage_history (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    comment character varying(255),
    outcome character varying(255),
    applicant_id bigint,
    stage_id bigint,
    stage_approver_id bigint,
    vacant_id bigint,
    CONSTRAINT recruitment_approval_stage_history_outcome_check CHECK (((outcome)::text = ANY ((ARRAY['PENDING'::character varying, 'APPROVED'::character varying, 'REJECTED'::character varying, 'RETURNED'::character varying])::text[])))
);


--
-- Name: recruitment_approval_stage_history_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.recruitment_approval_stage_history_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: recruitment_approval_stage_history_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.recruitment_approval_stage_history_id_seq OWNED BY public.recruitment_approval_stage_history.id;


--
-- Name: recruitment_job_category; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.recruitment_job_category (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    category character varying(255),
    description character varying(255)
);


--
-- Name: recruitment_job_category_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.recruitment_job_category_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: recruitment_job_category_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.recruitment_job_category_id_seq OWNED BY public.recruitment_job_category.id;


--
-- Name: recruitment_job_vacant; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.recruitment_job_vacant (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    closing_date date NOT NULL,
    department_request boolean NOT NULL,
    description character varying(255) NOT NULL,
    job_type character varying(255),
    opening_date date NOT NULL,
    required integer NOT NULL,
    category_id bigint,
    designation_id bigint,
    section_id bigint,
    sub_department_id bigint,
    CONSTRAINT recruitment_job_vacant_job_type_check CHECK (((job_type)::text = ANY ((ARRAY['PERMENANT'::character varying, 'CONTRACT'::character varying, 'TEMPORARY'::character varying, 'INTERN'::character varying, 'GRADUATE_TRAINEE'::character varying])::text[])))
);


--
-- Name: recruitment_job_vacant_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.recruitment_job_vacant_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: recruitment_job_vacant_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.recruitment_job_vacant_id_seq OWNED BY public.recruitment_job_vacant.id;


--
-- Name: response_answer_option; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.response_answer_option (
    survey_response_answer_id bigint NOT NULL,
    answer_category_option_id bigint NOT NULL
);


--
-- Name: role; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.role (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    description character varying(255),
    name character varying(255)
);


--
-- Name: role_authorities; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.role_authorities (
    role_id bigint NOT NULL,
    authority_id bigint NOT NULL
);


--
-- Name: role_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.role_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: role_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.role_id_seq OWNED BY public.role.id;


--
-- Name: route; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.route (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    name character varying(255) NOT NULL,
    path character varying(255) NOT NULL,
    system_module_id bigint
);


--
-- Name: route_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.route_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: route_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.route_id_seq OWNED BY public.route.id;


--
-- Name: school_account; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.school_account (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    account_name character varying(255) NOT NULL,
    account_number character varying(255) NOT NULL,
    bank character varying(255) NOT NULL,
    institute_id bigint
);


--
-- Name: school_account_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.school_account_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: school_account_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.school_account_id_seq OWNED BY public.school_account.id;


--
-- Name: selection_scheme; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.selection_scheme (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    name character varying(255) NOT NULL
);


--
-- Name: selection_scheme_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.selection_scheme_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: selection_scheme_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.selection_scheme_id_seq OWNED BY public.selection_scheme.id;


--
-- Name: student_progression; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.student_progression (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    decision character varying(255),
    academic_student_id bigint,
    academic_year_id bigint
);


--
-- Name: student_progression_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.student_progression_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: student_progression_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.student_progression_id_seq OWNED BY public.student_progression.id;


--
-- Name: supplier; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.supplier (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    address character varying(255),
    email character varying(255),
    name character varying(255),
    phone_number character varying(255),
    status boolean
);


--
-- Name: supplier_document; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.supplier_document (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    doc_url character varying(255),
    valid_until date,
    document_type_id bigint,
    supplier_id bigint
);


--
-- Name: supplier_document_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.supplier_document_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: supplier_document_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.supplier_document_id_seq OWNED BY public.supplier_document.id;


--
-- Name: supplier_document_type; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.supplier_document_type (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    mandatory boolean,
    name character varying(255)
);


--
-- Name: supplier_document_type_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.supplier_document_type_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: supplier_document_type_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.supplier_document_type_id_seq OWNED BY public.supplier_document_type.id;


--
-- Name: supplier_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.supplier_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: supplier_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.supplier_id_seq OWNED BY public.supplier.id;


--
-- Name: supplier_quotation; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.supplier_quotation (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    amount_quoted double precision,
    delivery_period character varying(255),
    has_legal_documents boolean,
    has_praz boolean,
    has_tax boolean,
    has_vat boolean,
    header bigint,
    meets_requirements boolean,
    payment_terms character varying(255),
    quote_validity character varying(255),
    score double precision,
    supplier_id bigint,
    CONSTRAINT supplier_quotation_payment_terms_check CHECK (((payment_terms)::text = ANY ((ARRAY['NET30'::character varying, 'NET60'::character varying, 'NET90'::character varying, 'DUE_ON_RECEIPT'::character varying, 'CASH_IN_ADVANCE'::character varying, 'CASH_ON_DELIVERY'::character varying, 'LETTER_OF_CREDIT'::character varying, 'PAYMENT_IN_INSTALLMENTS'::character varying, 'DEFERRED_PAYMENT'::character varying, 'TRADE_CREDIT'::character varying])::text[])))
);


--
-- Name: supplier_quotation_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.supplier_quotation_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: supplier_quotation_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.supplier_quotation_id_seq OWNED BY public.supplier_quotation.id;


--
-- Name: survey_section; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.survey_section (
    survey_id bigint NOT NULL,
    section_id bigint NOT NULL
);


--
-- Name: system_currency; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.system_currency (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    code character varying(255) NOT NULL,
    default_currency boolean,
    name character varying(255) NOT NULL
);


--
-- Name: system_currency_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.system_currency_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: system_currency_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.system_currency_id_seq OWNED BY public.system_currency.id;


--
-- Name: system_module; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.system_module (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    name character varying(255) NOT NULL
);


--
-- Name: system_module_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.system_module_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: system_module_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.system_module_id_seq OWNED BY public.system_module.id;


--
-- Name: token; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.token (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    expired boolean NOT NULL,
    expiry_date timestamp(6) without time zone,
    value character varying(255) NOT NULL,
    user_id bigint NOT NULL
);


--
-- Name: token_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.token_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: token_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.token_id_seq OWNED BY public.token.id;


--
-- Name: user_authority; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.user_authority (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    authority_id bigint NOT NULL,
    user_id bigint NOT NULL
);


--
-- Name: user_authority_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.user_authority_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: user_authority_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.user_authority_id_seq OWNED BY public.user_authority.id;


--
-- Name: user_group; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.user_group (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    name character varying(255) NOT NULL
);


--
-- Name: user_group_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.user_group_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: user_group_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.user_group_id_seq OWNED BY public.user_group.id;


--
-- Name: users; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.users (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    email character varying(255) NOT NULL,
    enabled boolean NOT NULL,
    password character varying(255) NOT NULL,
    source_id bigint,
    source_type character varying(255),
    username character varying(255) NOT NULL,
    campus_id bigint,
    role_id bigint,
    user_group_id bigint NOT NULL,
    CONSTRAINT users_source_type_check CHECK (((source_type)::text = ANY ((ARRAY['EMPLOYEE'::character varying, 'STUDENT'::character varying, 'SUPPLIER'::character varying, 'EXTERNAL_EXAMINER'::character varying])::text[])))
);


--
-- Name: users_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.users_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: users_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.users_id_seq OWNED BY public.users.id;


--
-- Name: admission_academic_year id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admission_academic_year ALTER COLUMN id SET DEFAULT nextval('public.admission_academic_year_id_seq'::regclass);


--
-- Name: admission_program id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admission_program ALTER COLUMN id SET DEFAULT nextval('public.admission_program_id_seq'::regclass);


--
-- Name: admission_selection_critea id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admission_selection_critea ALTER COLUMN id SET DEFAULT nextval('public.admission_selection_critea_id_seq'::regclass);


--
-- Name: admission_semester id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admission_semester ALTER COLUMN id SET DEFAULT nextval('public.admission_semester_id_seq'::regclass);


--
-- Name: admission_stage id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admission_stage ALTER COLUMN id SET DEFAULT nextval('public.admission_stage_id_seq'::regclass);


--
-- Name: admission_stage_approver id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admission_stage_approver ALTER COLUMN id SET DEFAULT nextval('public.admission_stage_approver_id_seq'::regclass);


--
-- Name: admission_stage_history id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admission_stage_history ALTER COLUMN id SET DEFAULT nextval('public.admission_stage_history_id_seq'::regclass);


--
-- Name: admission_student id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admission_student ALTER COLUMN id SET DEFAULT nextval('public.admission_student_id_seq'::regclass);


--
-- Name: admission_student_next_of_keen id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admission_student_next_of_keen ALTER COLUMN id SET DEFAULT nextval('public.admission_student_next_of_keen_id_seq'::regclass);


--
-- Name: admission_student_qualification id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admission_student_qualification ALTER COLUMN id SET DEFAULT nextval('public.admission_student_qualification_id_seq'::regclass);


--
-- Name: authority id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.authority ALTER COLUMN id SET DEFAULT nextval('public.authority_id_seq'::regclass);


--
-- Name: banks id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.banks ALTER COLUMN id SET DEFAULT nextval('public.banks_id_seq'::regclass);


--
-- Name: campus id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.campus ALTER COLUMN id SET DEFAULT nextval('public.campus_id_seq'::regclass);


--
-- Name: country id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.country ALTER COLUMN id SET DEFAULT nextval('public.country_id_seq'::regclass);


--
-- Name: curriculum_category id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_category ALTER COLUMN id SET DEFAULT nextval('public.curriculum_category_id_seq'::regclass);


--
-- Name: curriculum_course id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_course ALTER COLUMN id SET DEFAULT nextval('public.curriculum_course_id_seq'::regclass);


--
-- Name: curriculum_course_resource id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_course_resource ALTER COLUMN id SET DEFAULT nextval('public.curriculum_course_resource_id_seq'::regclass);


--
-- Name: curriculum_course_section id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_course_section ALTER COLUMN id SET DEFAULT nextval('public.curriculum_course_section_id_seq'::regclass);


--
-- Name: curriculum_grading_criteria id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_grading_criteria ALTER COLUMN id SET DEFAULT nextval('public.curriculum_grading_criteria_id_seq'::regclass);


--
-- Name: curriculum_outcome id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_outcome ALTER COLUMN id SET DEFAULT nextval('public.curriculum_outcome_id_seq'::regclass);


--
-- Name: curriculum_program id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_program ALTER COLUMN id SET DEFAULT nextval('public.curriculum_program_id_seq'::regclass);


--
-- Name: curriculum_rubic id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_rubic ALTER COLUMN id SET DEFAULT nextval('public.curriculum_rubic_id_seq'::regclass);


--
-- Name: ebmacademic_misconduct_case id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmacademic_misconduct_case ALTER COLUMN id SET DEFAULT nextval('public.ebmacademic_misconduct_case_id_seq'::regclass);


--
-- Name: ebmappeal id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmappeal ALTER COLUMN id SET DEFAULT nextval('public.ebmappeal_id_seq'::regclass);


--
-- Name: ebmboard_decision id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmboard_decision ALTER COLUMN id SET DEFAULT nextval('public.ebmboard_decision_id_seq'::regclass);


--
-- Name: ebmexamination_board_meeting id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmexamination_board_meeting ALTER COLUMN id SET DEFAULT nextval('public.ebmexamination_board_meeting_id_seq'::regclass);


--
-- Name: ebmexceptional_circumstance id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmexceptional_circumstance ALTER COLUMN id SET DEFAULT nextval('public.ebmexceptional_circumstance_id_seq'::regclass);


--
-- Name: ebmexternal_examiner id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmexternal_examiner ALTER COLUMN id SET DEFAULT nextval('public.ebmexternal_examiner_id_seq'::regclass);


--
-- Name: ebmexternal_examiner_report id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmexternal_examiner_report ALTER COLUMN id SET DEFAULT nextval('public.ebmexternal_examiner_report_id_seq'::regclass);


--
-- Name: ebminternal_moderation_report id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebminternal_moderation_report ALTER COLUMN id SET DEFAULT nextval('public.ebminternal_moderation_report_id_seq'::regclass);


--
-- Name: ebmmodule_mark_submission id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmmodule_mark_submission ALTER COLUMN id SET DEFAULT nextval('public.ebmmodule_mark_submission_id_seq'::regclass);


--
-- Name: ebmstudent_result id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmstudent_result ALTER COLUMN id SET DEFAULT nextval('public.ebmstudent_result_id_seq'::regclass);


--
-- Name: exam_management_exam id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.exam_management_exam ALTER COLUMN id SET DEFAULT nextval('public.exam_management_exam_id_seq'::regclass);


--
-- Name: exam_management_exam_attempt id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.exam_management_exam_attempt ALTER COLUMN id SET DEFAULT nextval('public.exam_management_exam_attempt_id_seq'::regclass);


--
-- Name: exam_management_option id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.exam_management_option ALTER COLUMN id SET DEFAULT nextval('public.exam_management_option_id_seq'::regclass);


--
-- Name: exam_management_question id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.exam_management_question ALTER COLUMN id SET DEFAULT nextval('public.exam_management_question_id_seq'::regclass);


--
-- Name: exam_management_student_answer id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.exam_management_student_answer ALTER COLUMN id SET DEFAULT nextval('public.exam_management_student_answer_id_seq'::regclass);


--
-- Name: group_authority id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.group_authority ALTER COLUMN id SET DEFAULT nextval('public.group_authority_id_seq'::regclass);


--
-- Name: holiday_definitions id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.holiday_definitions ALTER COLUMN id SET DEFAULT nextval('public.holiday_definitions_id_seq'::regclass);


--
-- Name: holidays id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.holidays ALTER COLUMN id SET DEFAULT nextval('public.holidays_id_seq'::regclass);


--
-- Name: human_resorce_employment_history id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resorce_employment_history ALTER COLUMN id SET DEFAULT nextval('public.human_resorce_employment_history_id_seq'::regclass);


--
-- Name: human_resource_department id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_department ALTER COLUMN id SET DEFAULT nextval('public.human_resource_department_id_seq'::regclass);


--
-- Name: human_resource_designation id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_designation ALTER COLUMN id SET DEFAULT nextval('public.human_resource_designation_id_seq'::regclass);


--
-- Name: human_resource_employee id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_employee ALTER COLUMN id SET DEFAULT nextval('public.human_resource_employee_id_seq'::regclass);


--
-- Name: human_resource_employee_bank id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_employee_bank ALTER COLUMN id SET DEFAULT nextval('public.human_resource_employee_bank_id_seq'::regclass);


--
-- Name: human_resource_employee_dependant id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_employee_dependant ALTER COLUMN id SET DEFAULT nextval('public.human_resource_employee_dependant_id_seq'::regclass);


--
-- Name: human_resource_employee_document id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_employee_document ALTER COLUMN id SET DEFAULT nextval('public.human_resource_employee_document_id_seq'::regclass);


--
-- Name: human_resource_employee_grade id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_employee_grade ALTER COLUMN id SET DEFAULT nextval('public.human_resource_employee_grade_id_seq'::regclass);


--
-- Name: human_resource_employee_next_of_keen id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_employee_next_of_keen ALTER COLUMN id SET DEFAULT nextval('public.human_resource_employee_next_of_keen_id_seq'::regclass);


--
-- Name: human_resource_engagement_analysis_result id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_engagement_analysis_result ALTER COLUMN id SET DEFAULT nextval('public.human_resource_engagement_analysis_result_id_seq'::regclass);


--
-- Name: human_resource_engagement_answer_category id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_engagement_answer_category ALTER COLUMN id SET DEFAULT nextval('public.human_resource_engagement_answer_category_id_seq'::regclass);


--
-- Name: human_resource_engagement_answer_category_option id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_engagement_answer_category_option ALTER COLUMN id SET DEFAULT nextval('public.human_resource_engagement_answer_category_option_id_seq'::regclass);


--
-- Name: human_resource_engagement_question id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_engagement_question ALTER COLUMN id SET DEFAULT nextval('public.human_resource_engagement_question_id_seq'::regclass);


--
-- Name: human_resource_engagement_section id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_engagement_section ALTER COLUMN id SET DEFAULT nextval('public.human_resource_engagement_section_id_seq'::regclass);


--
-- Name: human_resource_engagement_survey id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_engagement_survey ALTER COLUMN id SET DEFAULT nextval('public.human_resource_engagement_survey_id_seq'::regclass);


--
-- Name: human_resource_engagement_survey_response id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_engagement_survey_response ALTER COLUMN id SET DEFAULT nextval('public.human_resource_engagement_survey_response_id_seq'::regclass);


--
-- Name: human_resource_engagement_survey_response_answer id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_engagement_survey_response_answer ALTER COLUMN id SET DEFAULT nextval('public.human_resource_engagement_survey_response_answer_id_seq'::regclass);


--
-- Name: human_resource_leave_accrual id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_accrual ALTER COLUMN id SET DEFAULT nextval('public.human_resource_leave_accrual_id_seq'::regclass);


--
-- Name: human_resource_leave_application id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_application ALTER COLUMN id SET DEFAULT nextval('public.human_resource_leave_application_id_seq'::regclass);


--
-- Name: human_resource_leave_approval_stage id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_approval_stage ALTER COLUMN id SET DEFAULT nextval('public.human_resource_leave_approval_stage_id_seq'::regclass);


--
-- Name: human_resource_leave_approval_stage_history id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_approval_stage_history ALTER COLUMN id SET DEFAULT nextval('public.human_resource_leave_approval_stage_history_id_seq'::regclass);


--
-- Name: human_resource_leave_attachment_type id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_attachment_type ALTER COLUMN id SET DEFAULT nextval('public.human_resource_leave_attachment_type_id_seq'::regclass);


--
-- Name: human_resource_leave_balance id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_balance ALTER COLUMN id SET DEFAULT nextval('public.human_resource_leave_balance_id_seq'::regclass);


--
-- Name: human_resource_leave_calendar id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_calendar ALTER COLUMN id SET DEFAULT nextval('public.human_resource_leave_calendar_id_seq'::regclass);


--
-- Name: human_resource_leave_carry_over id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_carry_over ALTER COLUMN id SET DEFAULT nextval('public.human_resource_leave_carry_over_id_seq'::regclass);


--
-- Name: human_resource_leave_extension id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_extension ALTER COLUMN id SET DEFAULT nextval('public.human_resource_leave_extension_id_seq'::regclass);


--
-- Name: human_resource_leave_ledger id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_ledger ALTER COLUMN id SET DEFAULT nextval('public.human_resource_leave_ledger_id_seq'::regclass);


--
-- Name: human_resource_leave_stage_approver id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_stage_approver ALTER COLUMN id SET DEFAULT nextval('public.human_resource_leave_stage_approver_id_seq'::regclass);


--
-- Name: human_resource_leave_type id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_type ALTER COLUMN id SET DEFAULT nextval('public.human_resource_leave_type_id_seq'::regclass);


--
-- Name: human_resource_leave_type_applicant_stage id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_type_applicant_stage ALTER COLUMN id SET DEFAULT nextval('public.human_resource_leave_type_applicant_stage_id_seq'::regclass);


--
-- Name: human_resource_payroll id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll ALTER COLUMN id SET DEFAULT nextval('public.human_resource_payroll_id_seq'::regclass);


--
-- Name: human_resource_payroll_contribution id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_contribution ALTER COLUMN id SET DEFAULT nextval('public.human_resource_payroll_contribution_id_seq'::regclass);


--
-- Name: human_resource_payroll_deduction id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_deduction ALTER COLUMN id SET DEFAULT nextval('public.human_resource_payroll_deduction_id_seq'::regclass);


--
-- Name: human_resource_payroll_item id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_item ALTER COLUMN id SET DEFAULT nextval('public.human_resource_payroll_item_id_seq'::regclass);


--
-- Name: human_resource_payroll_pay_component id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_pay_component ALTER COLUMN id SET DEFAULT nextval('public.human_resource_payroll_pay_component_id_seq'::regclass);


--
-- Name: human_resource_payroll_pay_grade id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_pay_grade ALTER COLUMN id SET DEFAULT nextval('public.human_resource_payroll_pay_grade_id_seq'::regclass);


--
-- Name: human_resource_payroll_pay_period id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_pay_period ALTER COLUMN id SET DEFAULT nextval('public.human_resource_payroll_pay_period_id_seq'::regclass);


--
-- Name: human_resource_payroll_pay_rate id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_pay_rate ALTER COLUMN id SET DEFAULT nextval('public.human_resource_payroll_pay_rate_id_seq'::regclass);


--
-- Name: human_resource_payroll_payslip id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_payslip ALTER COLUMN id SET DEFAULT nextval('public.human_resource_payroll_payslip_id_seq'::regclass);


--
-- Name: human_resource_payroll_tax_bracket id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_tax_bracket ALTER COLUMN id SET DEFAULT nextval('public.human_resource_payroll_tax_bracket_id_seq'::regclass);


--
-- Name: human_resource_payroll_time_off id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_time_off ALTER COLUMN id SET DEFAULT nextval('public.human_resource_payroll_time_off_id_seq'::regclass);


--
-- Name: human_resource_payroll_time_off_type id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_time_off_type ALTER COLUMN id SET DEFAULT nextval('public.human_resource_payroll_time_off_type_id_seq'::regclass);


--
-- Name: human_resource_section id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_section ALTER COLUMN id SET DEFAULT nextval('public.human_resource_section_id_seq'::regclass);


--
-- Name: human_resource_sub_department id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_sub_department ALTER COLUMN id SET DEFAULT nextval('public.human_resource_sub_department_id_seq'::regclass);


--
-- Name: human_resource_time_management id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_time_management ALTER COLUMN id SET DEFAULT nextval('public.human_resource_time_management_id_seq'::regclass);


--
-- Name: human_resource_time_tracking id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_time_tracking ALTER COLUMN id SET DEFAULT nextval('public.human_resource_time_tracking_id_seq'::regclass);


--
-- Name: institute id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.institute ALTER COLUMN id SET DEFAULT nextval('public.institute_id_seq'::regclass);


--
-- Name: internal_audit id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.internal_audit ALTER COLUMN id SET DEFAULT nextval('public.internal_audit_id_seq'::regclass);


--
-- Name: inventory_customer id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_customer ALTER COLUMN id SET DEFAULT nextval('public.inventory_customer_id_seq'::regclass);


--
-- Name: inventory_product id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_product ALTER COLUMN id SET DEFAULT nextval('public.inventory_product_id_seq'::regclass);


--
-- Name: inventory_purchase_order id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_purchase_order ALTER COLUMN id SET DEFAULT nextval('public.inventory_purchase_order_id_seq'::regclass);


--
-- Name: inventory_sales_order id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_sales_order ALTER COLUMN id SET DEFAULT nextval('public.inventory_sales_order_id_seq'::regclass);


--
-- Name: inventory_stock_adjustment id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_stock_adjustment ALTER COLUMN id SET DEFAULT nextval('public.inventory_stock_adjustment_id_seq'::regclass);


--
-- Name: inventory_stock_count id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_stock_count ALTER COLUMN id SET DEFAULT nextval('public.inventory_stock_count_id_seq'::regclass);


--
-- Name: inventory_transaction id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_transaction ALTER COLUMN id SET DEFAULT nextval('public.inventory_transaction_id_seq'::regclass);


--
-- Name: inventory_valuation id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_valuation ALTER COLUMN id SET DEFAULT nextval('public.inventory_valuation_id_seq'::regclass);


--
-- Name: inventory_warehouse id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_warehouse ALTER COLUMN id SET DEFAULT nextval('public.inventory_warehouse_id_seq'::regclass);


--
-- Name: library_author id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.library_author ALTER COLUMN id SET DEFAULT nextval('public.library_author_id_seq'::regclass);


--
-- Name: library_book id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.library_book ALTER COLUMN id SET DEFAULT nextval('public.library_book_id_seq'::regclass);


--
-- Name: library_book_reviews id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.library_book_reviews ALTER COLUMN id SET DEFAULT nextval('public.library_book_reviews_id_seq'::regclass);


--
-- Name: library_borrowing_record id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.library_borrowing_record ALTER COLUMN id SET DEFAULT nextval('public.library_borrowing_record_id_seq'::regclass);


--
-- Name: library_category id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.library_category ALTER COLUMN id SET DEFAULT nextval('public.library_category_id_seq'::regclass);


--
-- Name: library_fine id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.library_fine ALTER COLUMN id SET DEFAULT nextval('public.library_fine_id_seq'::regclass);


--
-- Name: library_reservation id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.library_reservation ALTER COLUMN id SET DEFAULT nextval('public.library_reservation_id_seq'::regclass);


--
-- Name: payment_method id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.payment_method ALTER COLUMN id SET DEFAULT nextval('public.payment_method_id_seq'::regclass);


--
-- Name: projects_budget id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.projects_budget ALTER COLUMN id SET DEFAULT nextval('public.projects_budget_id_seq'::regclass);


--
-- Name: projects_details id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.projects_details ALTER COLUMN id SET DEFAULT nextval('public.projects_details_id_seq'::regclass);


--
-- Name: projects_issues id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.projects_issues ALTER COLUMN id SET DEFAULT nextval('public.projects_issues_id_seq'::regclass);


--
-- Name: projects_milestones id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.projects_milestones ALTER COLUMN id SET DEFAULT nextval('public.projects_milestones_id_seq'::regclass);


--
-- Name: recruitment_applicant_approval_stage id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_approval_stage ALTER COLUMN id SET DEFAULT nextval('public.recruitment_applicant_approval_stage_id_seq'::regclass);


--
-- Name: recruitment_applicant_certificates id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_certificates ALTER COLUMN id SET DEFAULT nextval('public.recruitment_applicant_certificates_id_seq'::regclass);


--
-- Name: recruitment_applicant_detail id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_detail ALTER COLUMN id SET DEFAULT nextval('public.recruitment_applicant_detail_id_seq'::regclass);


--
-- Name: recruitment_applicant_education id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_education ALTER COLUMN id SET DEFAULT nextval('public.recruitment_applicant_education_id_seq'::regclass);


--
-- Name: recruitment_applicant_experience id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_experience ALTER COLUMN id SET DEFAULT nextval('public.recruitment_applicant_experience_id_seq'::regclass);


--
-- Name: recruitment_applicant_interview id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_interview ALTER COLUMN id SET DEFAULT nextval('public.recruitment_applicant_interview_id_seq'::regclass);


--
-- Name: recruitment_applicant_job_vacant_stage id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_job_vacant_stage ALTER COLUMN id SET DEFAULT nextval('public.recruitment_applicant_job_vacant_stage_id_seq'::regclass);


--
-- Name: recruitment_applicant_skill id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_skill ALTER COLUMN id SET DEFAULT nextval('public.recruitment_applicant_skill_id_seq'::regclass);


--
-- Name: recruitment_applicant_stage_approver id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_stage_approver ALTER COLUMN id SET DEFAULT nextval('public.recruitment_applicant_stage_approver_id_seq'::regclass);


--
-- Name: recruitment_approval_stage_history id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_approval_stage_history ALTER COLUMN id SET DEFAULT nextval('public.recruitment_approval_stage_history_id_seq'::regclass);


--
-- Name: recruitment_job_category id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_job_category ALTER COLUMN id SET DEFAULT nextval('public.recruitment_job_category_id_seq'::regclass);


--
-- Name: recruitment_job_vacant id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_job_vacant ALTER COLUMN id SET DEFAULT nextval('public.recruitment_job_vacant_id_seq'::regclass);


--
-- Name: role id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.role ALTER COLUMN id SET DEFAULT nextval('public.role_id_seq'::regclass);


--
-- Name: route id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.route ALTER COLUMN id SET DEFAULT nextval('public.route_id_seq'::regclass);


--
-- Name: school_account id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.school_account ALTER COLUMN id SET DEFAULT nextval('public.school_account_id_seq'::regclass);


--
-- Name: selection_scheme id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.selection_scheme ALTER COLUMN id SET DEFAULT nextval('public.selection_scheme_id_seq'::regclass);


--
-- Name: student_progression id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.student_progression ALTER COLUMN id SET DEFAULT nextval('public.student_progression_id_seq'::regclass);


--
-- Name: supplier id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.supplier ALTER COLUMN id SET DEFAULT nextval('public.supplier_id_seq'::regclass);


--
-- Name: supplier_document id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.supplier_document ALTER COLUMN id SET DEFAULT nextval('public.supplier_document_id_seq'::regclass);


--
-- Name: supplier_document_type id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.supplier_document_type ALTER COLUMN id SET DEFAULT nextval('public.supplier_document_type_id_seq'::regclass);


--
-- Name: supplier_quotation id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.supplier_quotation ALTER COLUMN id SET DEFAULT nextval('public.supplier_quotation_id_seq'::regclass);


--
-- Name: system_currency id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.system_currency ALTER COLUMN id SET DEFAULT nextval('public.system_currency_id_seq'::regclass);


--
-- Name: system_module id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.system_module ALTER COLUMN id SET DEFAULT nextval('public.system_module_id_seq'::regclass);


--
-- Name: token id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.token ALTER COLUMN id SET DEFAULT nextval('public.token_id_seq'::regclass);


--
-- Name: user_authority id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.user_authority ALTER COLUMN id SET DEFAULT nextval('public.user_authority_id_seq'::regclass);


--
-- Name: user_group id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.user_group ALTER COLUMN id SET DEFAULT nextval('public.user_group_id_seq'::regclass);


--
-- Name: users id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users ALTER COLUMN id SET DEFAULT nextval('public.users_id_seq'::regclass);


--
-- Name: admission_academic_year admission_academic_year_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admission_academic_year
    ADD CONSTRAINT admission_academic_year_pkey PRIMARY KEY (id);


--
-- Name: admission_program admission_program_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admission_program
    ADD CONSTRAINT admission_program_pkey PRIMARY KEY (id);


--
-- Name: admission_selection_critea admission_selection_critea_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admission_selection_critea
    ADD CONSTRAINT admission_selection_critea_pkey PRIMARY KEY (id);


--
-- Name: admission_semester admission_semester_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admission_semester
    ADD CONSTRAINT admission_semester_pkey PRIMARY KEY (id);


--
-- Name: admission_stage_approver admission_stage_approver_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admission_stage_approver
    ADD CONSTRAINT admission_stage_approver_pkey PRIMARY KEY (id);


--
-- Name: admission_stage_history admission_stage_history_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admission_stage_history
    ADD CONSTRAINT admission_stage_history_pkey PRIMARY KEY (id);


--
-- Name: admission_stage admission_stage_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admission_stage
    ADD CONSTRAINT admission_stage_pkey PRIMARY KEY (id);


--
-- Name: admission_student_next_of_keen admission_student_next_of_keen_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admission_student_next_of_keen
    ADD CONSTRAINT admission_student_next_of_keen_pkey PRIMARY KEY (id);


--
-- Name: admission_student admission_student_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admission_student
    ADD CONSTRAINT admission_student_pkey PRIMARY KEY (id);


--
-- Name: admission_student_qualification admission_student_qualification_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admission_student_qualification
    ADD CONSTRAINT admission_student_qualification_pkey PRIMARY KEY (id);


--
-- Name: authority authority_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.authority
    ADD CONSTRAINT authority_pkey PRIMARY KEY (id);


--
-- Name: banks banks_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.banks
    ADD CONSTRAINT banks_pkey PRIMARY KEY (id);


--
-- Name: book_authors book_authors_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.book_authors
    ADD CONSTRAINT book_authors_pkey PRIMARY KEY (book_id, author_id);


--
-- Name: book_categories book_categories_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.book_categories
    ADD CONSTRAINT book_categories_pkey PRIMARY KEY (book_id, category_id);


--
-- Name: campus campus_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.campus
    ADD CONSTRAINT campus_pkey PRIMARY KEY (id);


--
-- Name: country country_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.country
    ADD CONSTRAINT country_pkey PRIMARY KEY (id);


--
-- Name: curriculum_category curriculum_category_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_category
    ADD CONSTRAINT curriculum_category_pkey PRIMARY KEY (id);


--
-- Name: curriculum_course curriculum_course_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_course
    ADD CONSTRAINT curriculum_course_pkey PRIMARY KEY (id);


--
-- Name: curriculum_course_resource curriculum_course_resource_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_course_resource
    ADD CONSTRAINT curriculum_course_resource_pkey PRIMARY KEY (id);


--
-- Name: curriculum_course_section curriculum_course_section_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_course_section
    ADD CONSTRAINT curriculum_course_section_pkey PRIMARY KEY (id);


--
-- Name: curriculum_grading_criteria curriculum_grading_criteria_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_grading_criteria
    ADD CONSTRAINT curriculum_grading_criteria_pkey PRIMARY KEY (id);


--
-- Name: curriculum_outcome curriculum_outcome_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_outcome
    ADD CONSTRAINT curriculum_outcome_pkey PRIMARY KEY (id);


--
-- Name: curriculum_program curriculum_program_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_program
    ADD CONSTRAINT curriculum_program_pkey PRIMARY KEY (id);


--
-- Name: curriculum_rubic curriculum_rubic_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_rubic
    ADD CONSTRAINT curriculum_rubic_pkey PRIMARY KEY (id);


--
-- Name: ebmacademic_misconduct_case ebmacademic_misconduct_case_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmacademic_misconduct_case
    ADD CONSTRAINT ebmacademic_misconduct_case_pkey PRIMARY KEY (id);


--
-- Name: ebmappeal ebmappeal_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmappeal
    ADD CONSTRAINT ebmappeal_pkey PRIMARY KEY (id);


--
-- Name: ebmboard_decision ebmboard_decision_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmboard_decision
    ADD CONSTRAINT ebmboard_decision_pkey PRIMARY KEY (id);


--
-- Name: ebmexamination_board_meeting ebmexamination_board_meeting_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmexamination_board_meeting
    ADD CONSTRAINT ebmexamination_board_meeting_pkey PRIMARY KEY (id);


--
-- Name: ebmexceptional_circumstance ebmexceptional_circumstance_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmexceptional_circumstance
    ADD CONSTRAINT ebmexceptional_circumstance_pkey PRIMARY KEY (id);


--
-- Name: ebmexternal_examiner ebmexternal_examiner_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmexternal_examiner
    ADD CONSTRAINT ebmexternal_examiner_pkey PRIMARY KEY (id);


--
-- Name: ebmexternal_examiner_report ebmexternal_examiner_report_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmexternal_examiner_report
    ADD CONSTRAINT ebmexternal_examiner_report_pkey PRIMARY KEY (id);


--
-- Name: ebminternal_moderation_report ebminternal_moderation_report_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebminternal_moderation_report
    ADD CONSTRAINT ebminternal_moderation_report_pkey PRIMARY KEY (id);


--
-- Name: ebmmodule_mark_submission ebmmodule_mark_submission_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmmodule_mark_submission
    ADD CONSTRAINT ebmmodule_mark_submission_pkey PRIMARY KEY (id);


--
-- Name: ebmstudent_result ebmstudent_result_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmstudent_result
    ADD CONSTRAINT ebmstudent_result_pkey PRIMARY KEY (id);


--
-- Name: elibrary_digital_file elibrary_digital_file_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.elibrary_digital_file
    ADD CONSTRAINT elibrary_digital_file_pkey PRIMARY KEY (book_id);


--
-- Name: exam_management_exam_attempt exam_management_exam_attempt_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.exam_management_exam_attempt
    ADD CONSTRAINT exam_management_exam_attempt_pkey PRIMARY KEY (id);


--
-- Name: exam_management_exam exam_management_exam_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.exam_management_exam
    ADD CONSTRAINT exam_management_exam_pkey PRIMARY KEY (id);


--
-- Name: exam_management_option exam_management_option_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.exam_management_option
    ADD CONSTRAINT exam_management_option_pkey PRIMARY KEY (id);


--
-- Name: exam_management_question exam_management_question_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.exam_management_question
    ADD CONSTRAINT exam_management_question_pkey PRIMARY KEY (id);


--
-- Name: exam_management_student_answer exam_management_student_answer_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.exam_management_student_answer
    ADD CONSTRAINT exam_management_student_answer_pkey PRIMARY KEY (id);


--
--


--
-- Name: group_authority group_authority_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.group_authority
    ADD CONSTRAINT group_authority_pkey PRIMARY KEY (id);


--
-- Name: holiday_definitions holiday_definitions_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.holiday_definitions
    ADD CONSTRAINT holiday_definitions_pkey PRIMARY KEY (id);


--
-- Name: holidays holidays_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.holidays
    ADD CONSTRAINT holidays_pkey PRIMARY KEY (id);


--
-- Name: human_resorce_employment_history human_resorce_employment_history_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resorce_employment_history
    ADD CONSTRAINT human_resorce_employment_history_pkey PRIMARY KEY (id);


--
-- Name: human_resource_department human_resource_department_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_department
    ADD CONSTRAINT human_resource_department_pkey PRIMARY KEY (id);


--
-- Name: human_resource_designation human_resource_designation_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_designation
    ADD CONSTRAINT human_resource_designation_pkey PRIMARY KEY (id);


--
-- Name: human_resource_employee_bank human_resource_employee_bank_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_employee_bank
    ADD CONSTRAINT human_resource_employee_bank_pkey PRIMARY KEY (id);


--
-- Name: human_resource_employee_dependant human_resource_employee_dependant_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_employee_dependant
    ADD CONSTRAINT human_resource_employee_dependant_pkey PRIMARY KEY (id);


--
-- Name: human_resource_employee_document human_resource_employee_document_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_employee_document
    ADD CONSTRAINT human_resource_employee_document_pkey PRIMARY KEY (id);


--
-- Name: human_resource_employee_grade human_resource_employee_grade_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_employee_grade
    ADD CONSTRAINT human_resource_employee_grade_pkey PRIMARY KEY (id);


--
-- Name: human_resource_employee_next_of_keen human_resource_employee_next_of_keen_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_employee_next_of_keen
    ADD CONSTRAINT human_resource_employee_next_of_keen_pkey PRIMARY KEY (id);


--
-- Name: human_resource_employee human_resource_employee_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_employee
    ADD CONSTRAINT human_resource_employee_pkey PRIMARY KEY (id);


--
-- Name: human_resource_engagement_analysis_result human_resource_engagement_analysis_result_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_engagement_analysis_result
    ADD CONSTRAINT human_resource_engagement_analysis_result_pkey PRIMARY KEY (id);


--
-- Name: human_resource_engagement_answer_category_option human_resource_engagement_answer_category_option_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_engagement_answer_category_option
    ADD CONSTRAINT human_resource_engagement_answer_category_option_pkey PRIMARY KEY (id);


--
-- Name: human_resource_engagement_answer_category human_resource_engagement_answer_category_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_engagement_answer_category
    ADD CONSTRAINT human_resource_engagement_answer_category_pkey PRIMARY KEY (id);


--
-- Name: human_resource_engagement_question human_resource_engagement_question_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_engagement_question
    ADD CONSTRAINT human_resource_engagement_question_pkey PRIMARY KEY (id);


--
-- Name: human_resource_engagement_section human_resource_engagement_section_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_engagement_section
    ADD CONSTRAINT human_resource_engagement_section_pkey PRIMARY KEY (id);


--
-- Name: human_resource_engagement_survey human_resource_engagement_survey_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_engagement_survey
    ADD CONSTRAINT human_resource_engagement_survey_pkey PRIMARY KEY (id);


--
-- Name: human_resource_engagement_survey_response_answer human_resource_engagement_survey_response_answer_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_engagement_survey_response_answer
    ADD CONSTRAINT human_resource_engagement_survey_response_answer_pkey PRIMARY KEY (id);


--
-- Name: human_resource_engagement_survey_response human_resource_engagement_survey_response_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_engagement_survey_response
    ADD CONSTRAINT human_resource_engagement_survey_response_pkey PRIMARY KEY (id);


--
-- Name: human_resource_leave_accrual human_resource_leave_accrual_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_accrual
    ADD CONSTRAINT human_resource_leave_accrual_pkey PRIMARY KEY (id);


--
-- Name: human_resource_leave_application human_resource_leave_application_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_application
    ADD CONSTRAINT human_resource_leave_application_pkey PRIMARY KEY (id);


--
-- Name: human_resource_leave_approval_stage_history human_resource_leave_approval_stage_history_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_approval_stage_history
    ADD CONSTRAINT human_resource_leave_approval_stage_history_pkey PRIMARY KEY (id);


--
-- Name: human_resource_leave_approval_stage human_resource_leave_approval_stage_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_approval_stage
    ADD CONSTRAINT human_resource_leave_approval_stage_pkey PRIMARY KEY (id);


--
-- Name: human_resource_leave_attachment_type human_resource_leave_attachment_type_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_attachment_type
    ADD CONSTRAINT human_resource_leave_attachment_type_pkey PRIMARY KEY (id);


--
-- Name: human_resource_leave_balance human_resource_leave_balance_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_balance
    ADD CONSTRAINT human_resource_leave_balance_pkey PRIMARY KEY (id);


--
-- Name: human_resource_leave_calendar human_resource_leave_calendar_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_calendar
    ADD CONSTRAINT human_resource_leave_calendar_pkey PRIMARY KEY (id);


--
-- Name: human_resource_leave_carry_over human_resource_leave_carry_over_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_carry_over
    ADD CONSTRAINT human_resource_leave_carry_over_pkey PRIMARY KEY (id);


--
-- Name: human_resource_leave_extension human_resource_leave_extension_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_extension
    ADD CONSTRAINT human_resource_leave_extension_pkey PRIMARY KEY (id);


--
-- Name: human_resource_leave_ledger human_resource_leave_ledger_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_ledger
    ADD CONSTRAINT human_resource_leave_ledger_pkey PRIMARY KEY (id);


--
-- Name: human_resource_leave_stage_approver human_resource_leave_stage_approver_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_stage_approver
    ADD CONSTRAINT human_resource_leave_stage_approver_pkey PRIMARY KEY (id);


--
-- Name: human_resource_leave_type_applicant_stage human_resource_leave_type_applicant_stage_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_type_applicant_stage
    ADD CONSTRAINT human_resource_leave_type_applicant_stage_pkey PRIMARY KEY (id);


--
-- Name: human_resource_leave_type human_resource_leave_type_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_type
    ADD CONSTRAINT human_resource_leave_type_pkey PRIMARY KEY (id);


--
-- Name: human_resource_payroll_contribution human_resource_payroll_contribution_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_contribution
    ADD CONSTRAINT human_resource_payroll_contribution_pkey PRIMARY KEY (id);


--
-- Name: human_resource_payroll_deduction human_resource_payroll_deduction_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_deduction
    ADD CONSTRAINT human_resource_payroll_deduction_pkey PRIMARY KEY (id);


--
-- Name: human_resource_payroll_item human_resource_payroll_item_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_item
    ADD CONSTRAINT human_resource_payroll_item_pkey PRIMARY KEY (id);


--
-- Name: human_resource_payroll_pay_component human_resource_payroll_pay_component_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_pay_component
    ADD CONSTRAINT human_resource_payroll_pay_component_pkey PRIMARY KEY (id);


--
-- Name: human_resource_payroll_pay_grade human_resource_payroll_pay_grade_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_pay_grade
    ADD CONSTRAINT human_resource_payroll_pay_grade_pkey PRIMARY KEY (id);


--
-- Name: human_resource_payroll_pay_period human_resource_payroll_pay_period_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_pay_period
    ADD CONSTRAINT human_resource_payroll_pay_period_pkey PRIMARY KEY (id);


--
-- Name: human_resource_payroll_pay_rate human_resource_payroll_pay_rate_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_pay_rate
    ADD CONSTRAINT human_resource_payroll_pay_rate_pkey PRIMARY KEY (id);


--
-- Name: human_resource_payroll_payslip human_resource_payroll_payslip_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_payslip
    ADD CONSTRAINT human_resource_payroll_payslip_pkey PRIMARY KEY (id);


--
-- Name: human_resource_payroll human_resource_payroll_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll
    ADD CONSTRAINT human_resource_payroll_pkey PRIMARY KEY (id);


--
-- Name: human_resource_payroll_tax_bracket human_resource_payroll_tax_bracket_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_tax_bracket
    ADD CONSTRAINT human_resource_payroll_tax_bracket_pkey PRIMARY KEY (id);


--
-- Name: human_resource_payroll_time_off human_resource_payroll_time_off_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_time_off
    ADD CONSTRAINT human_resource_payroll_time_off_pkey PRIMARY KEY (id);


--
-- Name: human_resource_payroll_time_off_type human_resource_payroll_time_off_type_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_time_off_type
    ADD CONSTRAINT human_resource_payroll_time_off_type_pkey PRIMARY KEY (id);


--
-- Name: human_resource_section human_resource_section_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_section
    ADD CONSTRAINT human_resource_section_pkey PRIMARY KEY (id);


--
-- Name: human_resource_sub_department human_resource_sub_department_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_sub_department
    ADD CONSTRAINT human_resource_sub_department_pkey PRIMARY KEY (id);


--
-- Name: human_resource_time_management human_resource_time_management_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_time_management
    ADD CONSTRAINT human_resource_time_management_pkey PRIMARY KEY (id);


--
-- Name: human_resource_time_tracking human_resource_time_tracking_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_time_tracking
    ADD CONSTRAINT human_resource_time_tracking_pkey PRIMARY KEY (id);


--
-- Name: institute institute_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.institute
    ADD CONSTRAINT institute_pkey PRIMARY KEY (id);


--
-- Name: internal_audit internal_audit_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.internal_audit
    ADD CONSTRAINT internal_audit_pkey PRIMARY KEY (id);


--
-- Name: inventory_customer inventory_customer_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_customer
    ADD CONSTRAINT inventory_customer_pkey PRIMARY KEY (id);


--
-- Name: inventory_product inventory_product_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_product
    ADD CONSTRAINT inventory_product_pkey PRIMARY KEY (id);


--
-- Name: inventory_purchase_order inventory_purchase_order_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_purchase_order
    ADD CONSTRAINT inventory_purchase_order_pkey PRIMARY KEY (id);


--
-- Name: inventory_sales_order inventory_sales_order_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_sales_order
    ADD CONSTRAINT inventory_sales_order_pkey PRIMARY KEY (id);


--
-- Name: inventory_stock_adjustment inventory_stock_adjustment_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_stock_adjustment
    ADD CONSTRAINT inventory_stock_adjustment_pkey PRIMARY KEY (id);


--
-- Name: inventory_stock_count inventory_stock_count_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_stock_count
    ADD CONSTRAINT inventory_stock_count_pkey PRIMARY KEY (id);


--
-- Name: inventory_transaction inventory_transaction_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_transaction
    ADD CONSTRAINT inventory_transaction_pkey PRIMARY KEY (id);


--
-- Name: inventory_valuation inventory_valuation_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_valuation
    ADD CONSTRAINT inventory_valuation_pkey PRIMARY KEY (id);


--
-- Name: inventory_warehouse inventory_warehouse_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_warehouse
    ADD CONSTRAINT inventory_warehouse_pkey PRIMARY KEY (id);


--
-- Name: library_author library_author_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.library_author
    ADD CONSTRAINT library_author_pkey PRIMARY KEY (id);


--
-- Name: library_book library_book_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.library_book
    ADD CONSTRAINT library_book_pkey PRIMARY KEY (id);


--
-- Name: library_book_reviews library_book_reviews_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.library_book_reviews
    ADD CONSTRAINT library_book_reviews_pkey PRIMARY KEY (id);


--
-- Name: library_borrowing_record library_borrowing_record_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.library_borrowing_record
    ADD CONSTRAINT library_borrowing_record_pkey PRIMARY KEY (id);


--
-- Name: library_category library_category_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.library_category
    ADD CONSTRAINT library_category_pkey PRIMARY KEY (id);


--
-- Name: library_fine library_fine_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.library_fine
    ADD CONSTRAINT library_fine_pkey PRIMARY KEY (id);


--
-- Name: library_reservation library_reservation_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.library_reservation
    ADD CONSTRAINT library_reservation_pkey PRIMARY KEY (id);


--
-- Name: meeting_attendees meeting_attendees_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.meeting_attendees
    ADD CONSTRAINT meeting_attendees_pkey PRIMARY KEY (meeting_id, user_id);


--
-- Name: payment_method payment_method_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.payment_method
    ADD CONSTRAINT payment_method_pkey PRIMARY KEY (id);


--
-- Name: projects_budget projects_budget_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.projects_budget
    ADD CONSTRAINT projects_budget_pkey PRIMARY KEY (id);


--
-- Name: projects_details projects_details_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.projects_details
    ADD CONSTRAINT projects_details_pkey PRIMARY KEY (id);


--
-- Name: projects_issues projects_issues_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.projects_issues
    ADD CONSTRAINT projects_issues_pkey PRIMARY KEY (id);


--
-- Name: projects_milestones projects_milestones_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.projects_milestones
    ADD CONSTRAINT projects_milestones_pkey PRIMARY KEY (id);


--
-- Name: recruitment_applicant_approval_stage recruitment_applicant_approval_stage_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_approval_stage
    ADD CONSTRAINT recruitment_applicant_approval_stage_pkey PRIMARY KEY (id);


--
-- Name: recruitment_applicant_certificates recruitment_applicant_certificates_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_certificates
    ADD CONSTRAINT recruitment_applicant_certificates_pkey PRIMARY KEY (id);


--
-- Name: recruitment_applicant_detail recruitment_applicant_detail_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_detail
    ADD CONSTRAINT recruitment_applicant_detail_pkey PRIMARY KEY (id);


--
-- Name: recruitment_applicant_education recruitment_applicant_education_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_education
    ADD CONSTRAINT recruitment_applicant_education_pkey PRIMARY KEY (id);


--
-- Name: recruitment_applicant_experience recruitment_applicant_experience_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_experience
    ADD CONSTRAINT recruitment_applicant_experience_pkey PRIMARY KEY (id);


--
-- Name: recruitment_applicant_interview recruitment_applicant_interview_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_interview
    ADD CONSTRAINT recruitment_applicant_interview_pkey PRIMARY KEY (id);


--
-- Name: recruitment_applicant_job_vacant_stage recruitment_applicant_job_vacant_stage_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_job_vacant_stage
    ADD CONSTRAINT recruitment_applicant_job_vacant_stage_pkey PRIMARY KEY (id);


--
-- Name: recruitment_applicant_skill recruitment_applicant_skill_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_skill
    ADD CONSTRAINT recruitment_applicant_skill_pkey PRIMARY KEY (id);


--
-- Name: recruitment_applicant_stage_approver recruitment_applicant_stage_approver_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_stage_approver
    ADD CONSTRAINT recruitment_applicant_stage_approver_pkey PRIMARY KEY (id);


--
-- Name: recruitment_approval_stage_history recruitment_approval_stage_history_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_approval_stage_history
    ADD CONSTRAINT recruitment_approval_stage_history_pkey PRIMARY KEY (id);


--
-- Name: recruitment_job_category recruitment_job_category_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_job_category
    ADD CONSTRAINT recruitment_job_category_pkey PRIMARY KEY (id);


--
-- Name: recruitment_job_vacant recruitment_job_vacant_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_job_vacant
    ADD CONSTRAINT recruitment_job_vacant_pkey PRIMARY KEY (id);


--
-- Name: role_authorities role_authorities_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.role_authorities
    ADD CONSTRAINT role_authorities_pkey PRIMARY KEY (role_id, authority_id);


--
-- Name: role role_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.role
    ADD CONSTRAINT role_pkey PRIMARY KEY (id);


--
-- Name: route route_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.route
    ADD CONSTRAINT route_pkey PRIMARY KEY (id);


--
-- Name: school_account school_account_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.school_account
    ADD CONSTRAINT school_account_pkey PRIMARY KEY (id);


--
-- Name: selection_scheme selection_scheme_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.selection_scheme
    ADD CONSTRAINT selection_scheme_pkey PRIMARY KEY (id);


--
-- Name: student_progression student_progression_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.student_progression
    ADD CONSTRAINT student_progression_pkey PRIMARY KEY (id);


--
-- Name: supplier_document supplier_document_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.supplier_document
    ADD CONSTRAINT supplier_document_pkey PRIMARY KEY (id);


--
-- Name: supplier_document_type supplier_document_type_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.supplier_document_type
    ADD CONSTRAINT supplier_document_type_pkey PRIMARY KEY (id);


--
-- Name: supplier supplier_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.supplier
    ADD CONSTRAINT supplier_pkey PRIMARY KEY (id);


--
-- Name: supplier_quotation supplier_quotation_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.supplier_quotation
    ADD CONSTRAINT supplier_quotation_pkey PRIMARY KEY (id);


--
-- Name: system_currency system_currency_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.system_currency
    ADD CONSTRAINT system_currency_pkey PRIMARY KEY (id);


--
-- Name: system_module system_module_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.system_module
    ADD CONSTRAINT system_module_pkey PRIMARY KEY (id);


--
-- Name: token token_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.token
    ADD CONSTRAINT token_pkey PRIMARY KEY (id);


--
-- Name: library_book_reviews uk11kyogi0rkwaujnk631jq7p4n; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.library_book_reviews
    ADD CONSTRAINT uk11kyogi0rkwaujnk631jq7p4n UNIQUE (user_id, book_id);


--
-- Name: holidays uk7nkeamugh5vbaf3wisaf6802j; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.holidays
    ADD CONSTRAINT uk7nkeamugh5vbaf3wisaf6802j UNIQUE (date);


--
-- Name: human_resource_section uk_1c1ojido6paddkhpirbekff4a; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_section
    ADD CONSTRAINT uk_1c1ojido6paddkhpirbekff4a UNIQUE (code);


--
-- Name: inventory_stock_adjustment uk_1h487lw4un85dhbwnyc7u8sb2; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_stock_adjustment
    ADD CONSTRAINT uk_1h487lw4un85dhbwnyc7u8sb2 UNIQUE (product_id);


--
-- Name: token uk_1ijv0rgb0nkfb1suvfxcewa0y; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.token
    ADD CONSTRAINT uk_1ijv0rgb0nkfb1suvfxcewa0y UNIQUE (value);


--
-- Name: supplier_document uk_1wqmsv61gir1r8oq8pqjbkgd5; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.supplier_document
    ADD CONSTRAINT uk_1wqmsv61gir1r8oq8pqjbkgd5 UNIQUE (document_type_id);


--
-- Name: recruitment_applicant_detail uk_2dcrxgvcl5amrnpnt0lwicya6; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_detail
    ADD CONSTRAINT uk_2dcrxgvcl5amrnpnt0lwicya6 UNIQUE (email);


--
-- Name: human_resource_payroll_pay_grade_designations uk_2kdqe6dwda20d6s6jaesvmhp8; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_pay_grade_designations
    ADD CONSTRAINT uk_2kdqe6dwda20d6s6jaesvmhp8 UNIQUE (designations_id);


--
-- Name: projects_details uk_2l0br041k3nu84bql8ip99fpk; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.projects_details
    ADD CONSTRAINT uk_2l0br041k3nu84bql8ip99fpk UNIQUE (code);


--
-- Name: curriculum_course uk_2m2o99g0bvsp4aa4vcniumqig; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_course
    ADD CONSTRAINT uk_2m2o99g0bvsp4aa4vcniumqig UNIQUE (curriculum_outcome_id);


--
-- Name: admission_stage_approver_employee uk_2njkgwf5eclqoun99md7j1qqp; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admission_stage_approver_employee
    ADD CONSTRAINT uk_2njkgwf5eclqoun99md7j1qqp UNIQUE (employee_id);


--
-- Name: projects_details uk_3gxrusl348y6as4eb0q0mwstu; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.projects_details
    ADD CONSTRAINT uk_3gxrusl348y6as4eb0q0mwstu UNIQUE (name);


--
-- Name: curriculum_course_section uk_4782gtbui6m98b82v69e5p8ax; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_course_section
    ADD CONSTRAINT uk_4782gtbui6m98b82v69e5p8ax UNIQUE (curriculum_outcome_id);


--
-- Name: human_resource_section uk_4v8ywmavur91a8qfqglc7w84h; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_section
    ADD CONSTRAINT uk_4v8ywmavur91a8qfqglc7w84h UNIQUE (name);


--
-- Name: human_resource_engagement_analysis_result uk_55axfcipqco5jspcq9fveb9h; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_engagement_analysis_result
    ADD CONSTRAINT uk_55axfcipqco5jspcq9fveb9h UNIQUE (survey_id);


--
-- Name: projects_details uk_57yv79tfj6ku2mre7n2w0spx5; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.projects_details
    ADD CONSTRAINT uk_57yv79tfj6ku2mre7n2w0spx5 UNIQUE (project_manager_id);


--
-- Name: human_resource_leave_accrual uk_5g221yyeuesdc9opg5cy1yp7h; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_accrual
    ADD CONSTRAINT uk_5g221yyeuesdc9opg5cy1yp7h UNIQUE (employee_id);


--
-- Name: human_resource_department uk_5jo49wkvbqa4b2s1wbp0y18n5; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_department
    ADD CONSTRAINT uk_5jo49wkvbqa4b2s1wbp0y18n5 UNIQUE (name);


--
-- Name: curriculum_course_section uk_698561marabln2r3sbdyyv4ik; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_course_section
    ADD CONSTRAINT uk_698561marabln2r3sbdyyv4ik UNIQUE (code);


--
-- Name: human_resource_employee_bank uk_69mt9cqq31eoo1l6h9jgmse7n; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_employee_bank
    ADD CONSTRAINT uk_69mt9cqq31eoo1l6h9jgmse7n UNIQUE (bank_id);


--
-- Name: users uk_6dotkott2kjsp8vw4d0m25fb7; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT uk_6dotkott2kjsp8vw4d0m25fb7 UNIQUE (email);


--
-- Name: curriculum_program uk_6h80ox6ksrswf0ks49gd67q33; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_program
    ADD CONSTRAINT uk_6h80ox6ksrswf0ks49gd67q33 UNIQUE (curriculum_outcome_id);


--
-- Name: human_resource_leave_ledger uk_77gkoc4gqsr3p1ra40eoai7d6; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_ledger
    ADD CONSTRAINT uk_77gkoc4gqsr3p1ra40eoai7d6 UNIQUE (employee_id);


--
-- Name: inventory_transaction uk_7frjsnf4cmderh9429igs41h9; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_transaction
    ADD CONSTRAINT uk_7frjsnf4cmderh9429igs41h9 UNIQUE (purchase_order_reference_id);


--
-- Name: library_book uk_84fwm1vgi8utiqfniqj9wfgja; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.library_book
    ADD CONSTRAINT uk_84fwm1vgi8utiqfniqj9wfgja UNIQUE (isbn);


--
-- Name: curriculum_course_section uk_8fyans8p51akrd1wdkxegwc86; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_course_section
    ADD CONSTRAINT uk_8fyans8p51akrd1wdkxegwc86 UNIQUE (curriculum_program_id);


--
-- Name: projects_budget uk_8lc00wfcbsrmjstbuj1wg0f7n; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.projects_budget
    ADD CONSTRAINT uk_8lc00wfcbsrmjstbuj1wg0f7n UNIQUE (project_id);


--
-- Name: human_resource_payroll_pay_rate_employee uk_8lfygxi9362n4xwsbwrynkq2a; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_pay_rate_employee
    ADD CONSTRAINT uk_8lfygxi9362n4xwsbwrynkq2a UNIQUE (employee_id);


--
-- Name: human_resource_leave_stage_approver uk_8q0o9f167pjdqs3dmyoykxsas; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_stage_approver
    ADD CONSTRAINT uk_8q0o9f167pjdqs3dmyoykxsas UNIQUE (approver_id);


--
-- Name: inventory_sales_order uk_8unr4qjvx791piw64ioka33lf; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_sales_order
    ADD CONSTRAINT uk_8unr4qjvx791piw64ioka33lf UNIQUE (customer_id);


--
-- Name: human_resource_leave_type_applicant_stage_history uk_97nw62h6o4httae09814ypv94; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_type_applicant_stage_history
    ADD CONSTRAINT uk_97nw62h6o4httae09814ypv94 UNIQUE (history_id);


--
-- Name: curriculum_course uk_99p4h9mi31h0xx6tshxjdlv93; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_course
    ADD CONSTRAINT uk_99p4h9mi31h0xx6tshxjdlv93 UNIQUE (code);


--
-- Name: inventory_transaction uk_9id7m837uhuvfrnfgb0v22pll; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_transaction
    ADD CONSTRAINT uk_9id7m837uhuvfrnfgb0v22pll UNIQUE (dest_warehouse_id);


--
-- Name: admission_academic_year_semester uk_9msvhtsoxvtopb6mo07sdwc54; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admission_academic_year_semester
    ADD CONSTRAINT uk_9msvhtsoxvtopb6mo07sdwc54 UNIQUE (semester_id);


--
-- Name: admission_program uk_9vqveigelqyxeg0gybpw9gts3; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admission_program
    ADD CONSTRAINT uk_9vqveigelqyxeg0gybpw9gts3 UNIQUE (program_id);


--
-- Name: human_resource_payroll_pay_grade uk_a7xn2ww16utar6kvxhooiiwom; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_pay_grade
    ADD CONSTRAINT uk_a7xn2ww16utar6kvxhooiiwom UNIQUE (pay_grade_name_id);


--
-- Name: human_resource_leave_type_documentation_requirements uk_ak4ip7sam12vb0pt9vbo37fn0; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_type_documentation_requirements
    ADD CONSTRAINT uk_ak4ip7sam12vb0pt9vbo37fn0 UNIQUE (documentation_requirements_id);


--
-- Name: inventory_stock_count uk_bn3rge04obsx20pgbfywis6sn; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_stock_count
    ADD CONSTRAINT uk_bn3rge04obsx20pgbfywis6sn UNIQUE (product_id);


--
-- Name: holiday_definitions uk_bva8jxklxydem2y6qtrwbeh3e; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.holiday_definitions
    ADD CONSTRAINT uk_bva8jxklxydem2y6qtrwbeh3e UNIQUE (name);


--
-- Name: system_currency uk_c5qioc4q2cl3i76fg84bw4tdx; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.system_currency
    ADD CONSTRAINT uk_c5qioc4q2cl3i76fg84bw4tdx UNIQUE (name);


--
-- Name: human_resource_sub_department uk_coki9abli4mrf70wwfenhbbnp; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_sub_department
    ADD CONSTRAINT uk_coki9abli4mrf70wwfenhbbnp UNIQUE (name);


--
-- Name: inventory_stock_count uk_cum688fwkhs50r70de84obnxw; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_stock_count
    ADD CONSTRAINT uk_cum688fwkhs50r70de84obnxw UNIQUE (warehouse_id);


--
-- Name: recruitment_job_vacant uk_daj2tm6ycxka5yxamodymkott; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_job_vacant
    ADD CONSTRAINT uk_daj2tm6ycxka5yxamodymkott UNIQUE (designation_id);


--
-- Name: inventory_sales_order_ordered_items uk_dy4b3wo182li21v0mf539nwcu; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_sales_order_ordered_items
    ADD CONSTRAINT uk_dy4b3wo182li21v0mf539nwcu UNIQUE (ordered_items_id);


--
-- Name: inventory_transaction uk_e3k22h4nimmdnqd5wy6mnu7rd; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_transaction
    ADD CONSTRAINT uk_e3k22h4nimmdnqd5wy6mnu7rd UNIQUE (warehouse_id);


--
-- Name: human_resource_employee uk_ea2tj8nl3ms44k8ub39uffjvk; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_employee
    ADD CONSTRAINT uk_ea2tj8nl3ms44k8ub39uffjvk UNIQUE (email);


--
-- Name: route uk_f3lgs2qk7xiov4gauscue1r7a; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.route
    ADD CONSTRAINT uk_f3lgs2qk7xiov4gauscue1r7a UNIQUE (path);


--
-- Name: authority_route uk_fqtrabfoc26234sq1gyypqdj; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.authority_route
    ADD CONSTRAINT uk_fqtrabfoc26234sq1gyypqdj UNIQUE (route_id);


--
-- Name: human_resource_leave_application_approval_stage_histories uk_fqxjbsu2lo726xwyt7kda1g88; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_application_approval_stage_histories
    ADD CONSTRAINT uk_fqxjbsu2lo726xwyt7kda1g88 UNIQUE (approval_stage_histories_id);


--
-- Name: human_resource_leave_application uk_fx1eeocynwxxepgmic0newna3; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_application
    ADD CONSTRAINT uk_fx1eeocynwxxepgmic0newna3 UNIQUE (employee_id);


--
-- Name: curriculum_outcome uk_fxtvl5dvp0ebx71mk1promrra; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_outcome
    ADD CONSTRAINT uk_fxtvl5dvp0ebx71mk1promrra UNIQUE (category_id);


--
-- Name: inventory_valuation uk_g1p6d2xynrd2rd2aj50exj5ph; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_valuation
    ADD CONSTRAINT uk_g1p6d2xynrd2rd2aj50exj5ph UNIQUE (product_id);


--
-- Name: token uk_g7im3j7f0g31yhl6qco2iboy5; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.token
    ADD CONSTRAINT uk_g7im3j7f0g31yhl6qco2iboy5 UNIQUE (user_id);


--
-- Name: banks uk_gfnfs2s5a771weqm28yvb2h5; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.banks
    ADD CONSTRAINT uk_gfnfs2s5a771weqm28yvb2h5 UNIQUE (name);


--
-- Name: human_resource_department uk_gowdelijn5f0nnfogeo9o75cm; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_department
    ADD CONSTRAINT uk_gowdelijn5f0nnfogeo9o75cm UNIQUE (code);


--
-- Name: human_resource_sub_department uk_gto08rlpvhf502dua2ei52vse; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_sub_department
    ADD CONSTRAINT uk_gto08rlpvhf502dua2ei52vse UNIQUE (code);


--
-- Name: recruitment_applicant_job_vacant_stage_history uk_h28r50u2k3fldrrmiewkwkcm5; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_job_vacant_stage_history
    ADD CONSTRAINT uk_h28r50u2k3fldrrmiewkwkcm5 UNIQUE (history_id);


--
-- Name: human_resource_employee uk_h899ry17vry9gi0sxldv7fte7; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_employee
    ADD CONSTRAINT uk_h899ry17vry9gi0sxldv7fte7 UNIQUE (ecnumber);


--
-- Name: human_resource_employee uk_i00ej74bwqtoksnwpmmocavh6; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_employee
    ADD CONSTRAINT uk_i00ej74bwqtoksnwpmmocavh6 UNIQUE (applicant_id);


--
-- Name: inventory_stock_adjustment uk_iprqsvv7dm98jtf4rtcicmvgc; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_stock_adjustment
    ADD CONSTRAINT uk_iprqsvv7dm98jtf4rtcicmvgc UNIQUE (warehouse_id);


--
-- Name: inventory_purchase_order_ordered_items uk_ivq0d4khckm4fwc2sefr87741; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_purchase_order_ordered_items
    ADD CONSTRAINT uk_ivq0d4khckm4fwc2sefr87741 UNIQUE (ordered_items_id);


--
-- Name: human_resource_leave_balance uk_ja0klnnesynhjhcerhfxcvcpy; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_balance
    ADD CONSTRAINT uk_ja0klnnesynhjhcerhfxcvcpy UNIQUE (leave_type_id);


--
-- Name: authority uk_jdeu5vgpb8k5ptsqhrvamuad2; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.authority
    ADD CONSTRAINT uk_jdeu5vgpb8k5ptsqhrvamuad2 UNIQUE (name);


--
-- Name: library_category uk_jgmpmnc6gxj5geiu7j1jsa79p; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.library_category
    ADD CONSTRAINT uk_jgmpmnc6gxj5geiu7j1jsa79p UNIQUE (name);


--
-- Name: inventory_transaction uk_jmru9pd73lsm4hb0678ly9mvs; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_transaction
    ADD CONSTRAINT uk_jmru9pd73lsm4hb0678ly9mvs UNIQUE (product_id);


--
-- Name: library_fine uk_jr8d8rf0wjxe4m5gckaj94edi; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.library_fine
    ADD CONSTRAINT uk_jr8d8rf0wjxe4m5gckaj94edi UNIQUE (borrowing_record_id);


--
-- Name: student_progression uk_juokb61y471a50gtp406vivn; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.student_progression
    ADD CONSTRAINT uk_juokb61y471a50gtp406vivn UNIQUE (academic_year_id);


--
-- Name: projects_issues uk_jxh5usrxds7gpl13v40oic1cy; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.projects_issues
    ADD CONSTRAINT uk_jxh5usrxds7gpl13v40oic1cy UNIQUE (project_id);


--
-- Name: user_group uk_kas9w8ead0ska5n3csefp2bpp; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.user_group
    ADD CONSTRAINT uk_kas9w8ead0ska5n3csefp2bpp UNIQUE (name);


--
-- Name: recruitment_applicant_stage_approver uk_kbs5042wi2qiw8vetk723mj52; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_stage_approver
    ADD CONSTRAINT uk_kbs5042wi2qiw8vetk723mj52 UNIQUE (approver_id);


--
-- Name: human_resource_leave_carry_over uk_kkxrso44yliownkqos90bg9o1; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_carry_over
    ADD CONSTRAINT uk_kkxrso44yliownkqos90bg9o1 UNIQUE (employee_id);


--
-- Name: human_resource_leave_approval_stage_history uk_l5j8w3v4jdj9fs8obxra1s3ts; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_approval_stage_history
    ADD CONSTRAINT uk_l5j8w3v4jdj9fs8obxra1s3ts UNIQUE (leave_approval_stage_id);


--
-- Name: country uk_llidyp77h6xkeokpbmoy710d4; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.country
    ADD CONSTRAINT uk_llidyp77h6xkeokpbmoy710d4 UNIQUE (name);


--
-- Name: campus uk_lwt9w8c1jhw24upw55r6bmpdi; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.campus
    ADD CONSTRAINT uk_lwt9w8c1jhw24upw55r6bmpdi UNIQUE (code);


--
-- Name: student_progression uk_m591i6wwaqhvyktki7pvy0brr; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.student_progression
    ADD CONSTRAINT uk_m591i6wwaqhvyktki7pvy0brr UNIQUE (academic_student_id);


--
-- Name: system_currency uk_m8ry61nwo7mryaww3nvup37f1; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.system_currency
    ADD CONSTRAINT uk_m8ry61nwo7mryaww3nvup37f1 UNIQUE (code);


--
-- Name: human_resource_leave_ledger uk_m909y8l5ekipuk3bs110yw0eh; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_ledger
    ADD CONSTRAINT uk_m909y8l5ekipuk3bs110yw0eh UNIQUE (leave_type_id);


--
-- Name: human_resource_leave_carry_over uk_oaunxtiy3ejy6vulcpds8s3r8; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_carry_over
    ADD CONSTRAINT uk_oaunxtiy3ejy6vulcpds8s3r8 UNIQUE (leave_type_id);


--
-- Name: projects_milestones uk_ogb4g96mehto65bq0di9slo9q; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.projects_milestones
    ADD CONSTRAINT uk_ogb4g96mehto65bq0di9slo9q UNIQUE (project_id);


--
-- Name: human_resource_leave_application uk_pblval58cwlhgrnodcwjexd52; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_application
    ADD CONSTRAINT uk_pblval58cwlhgrnodcwjexd52 UNIQUE (leave_type_id);


--
-- Name: curriculum_outcome uk_q8q6doqvy1l84oum7y8o7vlbd; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_outcome
    ADD CONSTRAINT uk_q8q6doqvy1l84oum7y8o7vlbd UNIQUE (grading_id);


--
-- Name: human_resource_leave_extension uk_qqirif8d2illkgn7u5kxk84rh; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_extension
    ADD CONSTRAINT uk_qqirif8d2illkgn7u5kxk84rh UNIQUE (original_leave_id);


--
-- Name: users uk_r43af9ap4edm43mmtq01oddj6; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT uk_r43af9ap4edm43mmtq01oddj6 UNIQUE (username);


--
-- Name: recruitment_applicant_detail uk_r5qxlp6o4l1pm59ovjy5y4e8u; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_detail
    ADD CONSTRAINT uk_r5qxlp6o4l1pm59ovjy5y4e8u UNIQUE (phone_number);


--
-- Name: supplier_quotation uk_raxdu1y6i0x9ls4ea4cltyv9i; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.supplier_quotation
    ADD CONSTRAINT uk_raxdu1y6i0x9ls4ea4cltyv9i UNIQUE (supplier_id);


--
-- Name: inventory_transaction uk_rpx8260iy0yv2l9dibgoe6eik; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_transaction
    ADD CONSTRAINT uk_rpx8260iy0yv2l9dibgoe6eik UNIQUE (sales_order_reference_id);


--
-- Name: route uk_sq00o0gotg7jcw7154uvugfq5; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.route
    ADD CONSTRAINT uk_sq00o0gotg7jcw7154uvugfq5 UNIQUE (name);


--
-- Name: curriculum_program uk_sr71nodua42k0r10qrtgfohp3; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_program
    ADD CONSTRAINT uk_sr71nodua42k0r10qrtgfohp3 UNIQUE (code);


--
-- Name: human_resource_employee uk_t2eieh74dfeqd667t5pio4m52; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_employee
    ADD CONSTRAINT uk_t2eieh74dfeqd667t5pio4m52 UNIQUE (national_id);


--
-- Name: human_resource_leave_balance uk_tou15yock2fuv2ok0srm385ih; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_balance
    ADD CONSTRAINT uk_tou15yock2fuv2ok0srm385ih UNIQUE (employee_id);


--
-- Name: admission_semester uk_tqsijdq46dn6jvxf4i9i2epwf; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admission_semester
    ADD CONSTRAINT uk_tqsijdq46dn6jvxf4i9i2epwf UNIQUE (name);


--
-- Name: user_authority user_authority_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.user_authority
    ADD CONSTRAINT user_authority_pkey PRIMARY KEY (id);


--
-- Name: user_group user_group_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.user_group
    ADD CONSTRAINT user_group_pkey PRIMARY KEY (id);


--
-- Name: users users_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_pkey PRIMARY KEY (id);


--
--


--
-- Name: human_resource_designation fk109wxhxy752wamiwyu0s4wpy; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_designation
    ADD CONSTRAINT fk109wxhxy752wamiwyu0s4wpy FOREIGN KEY (pay_grade_id) REFERENCES public.human_resource_payroll_pay_grade(id);


--
-- Name: curriculum_course fk170be661bqas1rrtdo7pgy3rj; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_course
    ADD CONSTRAINT fk170be661bqas1rrtdo7pgy3rj FOREIGN KEY (curriculum_outcome_id) REFERENCES public.curriculum_outcome(id);


--
-- Name: recruitment_applicant_detail_vacancies fk1erod5x5pm2trx51ulcguw19b; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_detail_vacancies
    ADD CONSTRAINT fk1erod5x5pm2trx51ulcguw19b FOREIGN KEY (vacancies_id) REFERENCES public.recruitment_job_vacant(id);


--
-- Name: recruitment_approval_stage_history fk1ijkdjh9vsa755cijv6fvx66d; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_approval_stage_history
    ADD CONSTRAINT fk1ijkdjh9vsa755cijv6fvx66d FOREIGN KEY (stage_approver_id) REFERENCES public.recruitment_applicant_stage_approver(id);


--
-- Name: recruitment_applicant_job_vacant_stage fk1k5alm75x6od1xgh9vj54nkxy; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_job_vacant_stage
    ADD CONSTRAINT fk1k5alm75x6od1xgh9vj54nkxy FOREIGN KEY (applicant_detail_id) REFERENCES public.recruitment_applicant_detail(id);


--
-- Name: human_resource_employee_bank fk1ll426iptkq3eu8dq0u1068l9; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_employee_bank
    ADD CONSTRAINT fk1ll426iptkq3eu8dq0u1068l9 FOREIGN KEY (bank_id) REFERENCES public.banks(id);


--
-- Name: inventory_stock_adjustment fk1ry8ke8tpkf1vmbbdfr74o441; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_stock_adjustment
    ADD CONSTRAINT fk1ry8ke8tpkf1vmbbdfr74o441 FOREIGN KEY (product_id) REFERENCES public.inventory_product(id);


--
-- Name: exam_management_exam_attempt fk1uuenl217i5ufkbv58bed9vxw; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.exam_management_exam_attempt
    ADD CONSTRAINT fk1uuenl217i5ufkbv58bed9vxw FOREIGN KEY (exam_id) REFERENCES public.exam_management_exam(id);


--
-- Name: student_progression fk1xi7040gp9wg8wedfekguktil; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.student_progression
    ADD CONSTRAINT fk1xi7040gp9wg8wedfekguktil FOREIGN KEY (academic_student_id) REFERENCES public.admission_student(id);


--
-- Name: human_resource_engagement_survey_response fk2i3vydlkkgw3xel778tkghq4q; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_engagement_survey_response
    ADD CONSTRAINT fk2i3vydlkkgw3xel778tkghq4q FOREIGN KEY (survey_id) REFERENCES public.human_resource_engagement_survey(id);


--
-- Name: admission_stage_approver fk2m7uidxrb6dbyxl9g9xftyq9u; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admission_stage_approver
    ADD CONSTRAINT fk2m7uidxrb6dbyxl9g9xftyq9u FOREIGN KEY (stage_id) REFERENCES public.admission_stage(id);


--
-- Name: meeting_attendees fk2ok8604933c4xrov05cgtwh0t; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.meeting_attendees
    ADD CONSTRAINT fk2ok8604933c4xrov05cgtwh0t FOREIGN KEY (user_id) REFERENCES public.users(id);


--
-- Name: response_answer_option fk2tdrlrel2ti0rtlb4409sdcp6; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.response_answer_option
    ADD CONSTRAINT fk2tdrlrel2ti0rtlb4409sdcp6 FOREIGN KEY (answer_category_option_id) REFERENCES public.human_resource_engagement_answer_category_option(id);


--
-- Name: human_resource_employee fk2yrgsy9uwoplexadea6klvscx; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_employee
    ADD CONSTRAINT fk2yrgsy9uwoplexadea6klvscx FOREIGN KEY (section_id) REFERENCES public.human_resource_section(id);


--
-- Name: ebmexternal_examiner_report fk30rpkfvn4krfgjh5wt5l45wme; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmexternal_examiner_report
    ADD CONSTRAINT fk30rpkfvn4krfgjh5wt5l45wme FOREIGN KEY (ebm_external_examiner_id) REFERENCES public.ebmexternal_examiner(id);


--
-- Name: human_resource_engagement_survey_response_answer fk35ooxxlx3mmmlw1do2i9g56r2; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_engagement_survey_response_answer
    ADD CONSTRAINT fk35ooxxlx3mmmlw1do2i9g56r2 FOREIGN KEY (survey_response_id) REFERENCES public.human_resource_engagement_survey_response(id);


--
-- Name: admission_stage_approver_employee fk3728q09e8x0s6h3fbk90wvnch; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admission_stage_approver_employee
    ADD CONSTRAINT fk3728q09e8x0s6h3fbk90wvnch FOREIGN KEY (admission_stage_approver_id) REFERENCES public.admission_stage_approver(id);


--
-- Name: book_authors fk3ibggq79ojujdccp74tfga174; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.book_authors
    ADD CONSTRAINT fk3ibggq79ojujdccp74tfga174 FOREIGN KEY (author_id) REFERENCES public.library_author(id);


--
-- Name: inventory_transaction fk3j5jdas2xs76xib0g6x44eclj; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_transaction
    ADD CONSTRAINT fk3j5jdas2xs76xib0g6x44eclj FOREIGN KEY (sales_order_reference_id) REFERENCES public.inventory_sales_order(id);


--
-- Name: supplier_quotation fk3ljplwbmesdc009mpolq2oq3n; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.supplier_quotation
    ADD CONSTRAINT fk3ljplwbmesdc009mpolq2oq3n FOREIGN KEY (supplier_id) REFERENCES public.supplier(id);


--
-- Name: exam_management_student_answer fk3mwdav8v60or3e9k4u5yi40t7; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.exam_management_student_answer
    ADD CONSTRAINT fk3mwdav8v60or3e9k4u5yi40t7 FOREIGN KEY (question_id) REFERENCES public.exam_management_question(id);


--
-- Name: inventory_stock_count fk3powrwlet2mholaal8fj9dimi; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_stock_count
    ADD CONSTRAINT fk3powrwlet2mholaal8fj9dimi FOREIGN KEY (warehouse_id) REFERENCES public.inventory_warehouse(id);


--
-- Name: recruitment_job_vacant fk3tjhl3cfn1fq6frgske960nnk; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_job_vacant
    ADD CONSTRAINT fk3tjhl3cfn1fq6frgske960nnk FOREIGN KEY (category_id) REFERENCES public.recruitment_job_category(id);


--
-- Name: human_resource_leave_application_approval_stage_histories fk3w8nd34crdv4kf0ya4jt81tah; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_application_approval_stage_histories
    ADD CONSTRAINT fk3w8nd34crdv4kf0ya4jt81tah FOREIGN KEY (human_resource_leave_application_id) REFERENCES public.human_resource_leave_application(id);


--
-- Name: admission_academic_year_semester fk3wpchk3l844kvmmoqggx25hkb; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admission_academic_year_semester
    ADD CONSTRAINT fk3wpchk3l844kvmmoqggx25hkb FOREIGN KEY (admission_academic_year_id) REFERENCES public.admission_academic_year(id);


--
-- Name: book_authors fk437m6dcvt4eglvw51lpe1wvs4; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.book_authors
    ADD CONSTRAINT fk437m6dcvt4eglvw51lpe1wvs4 FOREIGN KEY (book_id) REFERENCES public.library_book(id);


--
-- Name: recruitment_applicant_detail_vacancies fk43bete1u2vuu43anp7au9peqq; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_detail_vacancies
    ADD CONSTRAINT fk43bete1u2vuu43anp7au9peqq FOREIGN KEY (recruitment_applicant_detail_id) REFERENCES public.recruitment_applicant_detail(id);


--
-- Name: human_resource_leave_carry_over fk45afr71qu4k8jc1bxuhump8ua; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_carry_over
    ADD CONSTRAINT fk45afr71qu4k8jc1bxuhump8ua FOREIGN KEY (employee_id) REFERENCES public.human_resource_employee(id);


--
-- Name: ebminternal_moderation_report fk48dkrgstawgv2t2wsa51pqktd; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebminternal_moderation_report
    ADD CONSTRAINT fk48dkrgstawgv2t2wsa51pqktd FOREIGN KEY (curriculum_course_id) REFERENCES public.curriculum_course(id);


--
-- Name: human_resource_leave_type_applicant_stage_history fk4a5q224cdvp6oj0douk9pxaxj; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_type_applicant_stage_history
    ADD CONSTRAINT fk4a5q224cdvp6oj0douk9pxaxj FOREIGN KEY (history_id) REFERENCES public.human_resource_leave_approval_stage_history(id);


--
-- Name: users fk4qu1gr772nnf6ve5af002rwya; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT fk4qu1gr772nnf6ve5af002rwya FOREIGN KEY (role_id) REFERENCES public.role(id);


--
-- Name: human_resource_payroll_time_off fk4y0om8om8xwumtku5qcg6am9h; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_time_off
    ADD CONSTRAINT fk4y0om8om8xwumtku5qcg6am9h FOREIGN KEY (time_off_type_id) REFERENCES public.human_resource_payroll_time_off_type(id);


--
-- Name: human_resource_time_tracking fk4y7v9do1s2alg9h744lv6vmh6; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_time_tracking
    ADD CONSTRAINT fk4y7v9do1s2alg9h744lv6vmh6 FOREIGN KEY (employee_id) REFERENCES public.human_resource_employee(id);


--
-- Name: library_book_reviews fk4yr04mcy8g3p0dwv04b6wdyx6; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.library_book_reviews
    ADD CONSTRAINT fk4yr04mcy8g3p0dwv04b6wdyx6 FOREIGN KEY (book_id) REFERENCES public.library_book(id);


--
-- Name: human_resource_payroll fk55231ij46lnxstkq0mb5756i1; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll
    ADD CONSTRAINT fk55231ij46lnxstkq0mb5756i1 FOREIGN KEY (pay_period_id) REFERENCES public.human_resource_payroll_pay_period(id);


--
-- Name: ebmboard_decision fk5jwsf8fqllx0u5e9sq8kxgnyh; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmboard_decision
    ADD CONSTRAINT fk5jwsf8fqllx0u5e9sq8kxgnyh FOREIGN KEY (recorded_by_id) REFERENCES public.users(id);


--
-- Name: admission_stage_history fk5mx2exhcsjywp6xx28fhmn5r9; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admission_stage_history
    ADD CONSTRAINT fk5mx2exhcsjywp6xx28fhmn5r9 FOREIGN KEY (stage_id) REFERENCES public.admission_stage(id);


--
-- Name: projects_details fk5q2l5m4auf6kjdu2qewab0i3o; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.projects_details
    ADD CONSTRAINT fk5q2l5m4auf6kjdu2qewab0i3o FOREIGN KEY (project_manager_id) REFERENCES public.human_resource_employee(id);


--
-- Name: route fk5rwhqtmbe7fm5ukl86gt93i7; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.route
    ADD CONSTRAINT fk5rwhqtmbe7fm5ukl86gt93i7 FOREIGN KEY (system_module_id) REFERENCES public.system_module(id);


--
-- Name: ebmappeal fk5u34jeqshko24613ku079einy; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmappeal
    ADD CONSTRAINT fk5u34jeqshko24613ku079einy FOREIGN KEY (student_id) REFERENCES public.admission_student(id);


--
-- Name: curriculum_rubic fk608wehfsew24se6i88s8qgndb; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_rubic
    ADD CONSTRAINT fk608wehfsew24se6i88s8qgndb FOREIGN KEY (grading_criteria_id) REFERENCES public.curriculum_grading_criteria(id);


--
-- Name: admission_program fk685ih8q0qoq1onnvgv56jp870; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admission_program
    ADD CONSTRAINT fk685ih8q0qoq1onnvgv56jp870 FOREIGN KEY (program_id) REFERENCES public.curriculum_program(id);


--
-- Name: human_resource_payroll_pay_grade_designations fk6akugv0qod3jjprpxpuovvjge; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_pay_grade_designations
    ADD CONSTRAINT fk6akugv0qod3jjprpxpuovvjge FOREIGN KEY (designations_id) REFERENCES public.human_resource_designation(id);


--
-- Name: human_resource_leave_type_applicant_stage fk6ktb2jyj762ex1ceiqh8vd01n; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_type_applicant_stage
    ADD CONSTRAINT fk6ktb2jyj762ex1ceiqh8vd01n FOREIGN KEY (leave_id) REFERENCES public.human_resource_leave_type(id);


--
-- Name: human_resource_sub_department fk6mc968vjcxbsssl9k43iqofks; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_sub_department
    ADD CONSTRAINT fk6mc968vjcxbsssl9k43iqofks FOREIGN KEY (sub_department_head_id) REFERENCES public.human_resource_employee(id);


--
-- Name: admission_student_qualification fk6mffdp2tc0s9i3hgh2la1h5nv; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admission_student_qualification
    ADD CONSTRAINT fk6mffdp2tc0s9i3hgh2la1h5nv FOREIGN KEY (student_id) REFERENCES public.admission_student(id);


--
-- Name: curriculum_program fk70umflqefisjjkn245bn6ktmc; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_program
    ADD CONSTRAINT fk70umflqefisjjkn245bn6ktmc FOREIGN KEY (sub_department_id) REFERENCES public.human_resource_sub_department(id);


--
-- Name: curriculum_course_section_employee fk779qkn4foxp5g7s7sfikp43kb; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_course_section_employee
    ADD CONSTRAINT fk779qkn4foxp5g7s7sfikp43kb FOREIGN KEY (curriculum_course_section_id) REFERENCES public.curriculum_course_section(id);


--
-- Name: human_resource_section fk77ie31159am81y81jkxj5bjww; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_section
    ADD CONSTRAINT fk77ie31159am81y81jkxj5bjww FOREIGN KEY (section_head_id) REFERENCES public.human_resource_employee(id);


--
-- Name: recruitment_applicant_experience fk7kk6q4soja9wtcyxm04t587cu; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_experience
    ADD CONSTRAINT fk7kk6q4soja9wtcyxm04t587cu FOREIGN KEY (applicant_id) REFERENCES public.recruitment_applicant_detail(id);


--
-- Name: recruitment_applicant_stage_approver fk7kv2gw2mwsn6sx50cbhnnsyu2; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_stage_approver
    ADD CONSTRAINT fk7kv2gw2mwsn6sx50cbhnnsyu2 FOREIGN KEY (stage_id) REFERENCES public.recruitment_applicant_approval_stage(id);


--
-- Name: ebmacademic_misconduct_case fk7p64xlnnfgxywepmawydjxkhn; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmacademic_misconduct_case
    ADD CONSTRAINT fk7p64xlnnfgxywepmawydjxkhn FOREIGN KEY (curriculum_course_id) REFERENCES public.curriculum_course(id);


--
-- Name: recruitment_applicant_stage_approver fk7pnpqs8fojy2blaw0vmlpfcck; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_stage_approver
    ADD CONSTRAINT fk7pnpqs8fojy2blaw0vmlpfcck FOREIGN KEY (approver_id) REFERENCES public.human_resource_employee(id);


--
-- Name: human_resource_leave_type_applicant_stage fk7qgadyu744psmcyc9j0gnhjhe; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_type_applicant_stage
    ADD CONSTRAINT fk7qgadyu744psmcyc9j0gnhjhe FOREIGN KEY (stage_id) REFERENCES public.human_resource_leave_approval_stage(id);


--
-- Name: human_resource_leave_ledger fk7r1aym8x38h1xe0w4c2sbfkb1; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_ledger
    ADD CONSTRAINT fk7r1aym8x38h1xe0w4c2sbfkb1 FOREIGN KEY (employee_id) REFERENCES public.human_resource_employee(id);


--
-- Name: admission_stage_history fk7yfmssb27l3msdofdcg7456pw; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admission_stage_history
    ADD CONSTRAINT fk7yfmssb27l3msdofdcg7456pw FOREIGN KEY (employee_id) REFERENCES public.human_resource_employee(id);


--
-- Name: survey_section fk80aydj01ocm86fiwraukkumex; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.survey_section
    ADD CONSTRAINT fk80aydj01ocm86fiwraukkumex FOREIGN KEY (section_id) REFERENCES public.human_resource_engagement_section(id);


--
-- Name: human_resource_leave_application_approval_stage_histories fk82s5c2chn883h8h3d7dbyr651; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_application_approval_stage_histories
    ADD CONSTRAINT fk82s5c2chn883h8h3d7dbyr651 FOREIGN KEY (approval_stage_histories_id) REFERENCES public.human_resource_leave_approval_stage_history(id);


--
-- Name: curriculum_course fk86d7p4j648y7wbc8u33b5qpva; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_course
    ADD CONSTRAINT fk86d7p4j648y7wbc8u33b5qpva FOREIGN KEY (curriculum_program_id) REFERENCES public.curriculum_program(id);


--
-- Name: role_authorities fk8dv2uo3imjpm4dmk7pge9v2vo; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.role_authorities
    ADD CONSTRAINT fk8dv2uo3imjpm4dmk7pge9v2vo FOREIGN KEY (role_id) REFERENCES public.role(id);


--
-- Name: human_resource_payroll_pay_grade_designations fk8kr685oarv4h0n77uo34ur6mn; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_pay_grade_designations
    ADD CONSTRAINT fk8kr685oarv4h0n77uo34ur6mn FOREIGN KEY (human_resource_payroll_pay_grade_id) REFERENCES public.human_resource_payroll_pay_grade(id);


--
-- Name: ebmacademic_misconduct_case fk8lt5929r3kb5ljl8ucsn64dun; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmacademic_misconduct_case
    ADD CONSTRAINT fk8lt5929r3kb5ljl8ucsn64dun FOREIGN KEY (student_id) REFERENCES public.admission_student(id);


--
-- Name: human_resource_engagement_survey_response_answer fk8tbnv7ifmet0ilrpk2s6yhyo4; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_engagement_survey_response_answer
    ADD CONSTRAINT fk8tbnv7ifmet0ilrpk2s6yhyo4 FOREIGN KEY (question_id) REFERENCES public.human_resource_engagement_question(id);


--
-- Name: human_resource_payroll_deduction fk8vgar26hjros1v2kysfgnjsn5; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_deduction
    ADD CONSTRAINT fk8vgar26hjros1v2kysfgnjsn5 FOREIGN KEY (employee_id) REFERENCES public.human_resource_employee(id);


--
-- Name: supplier_document fk8xif12vi5y82ctc45iiayfvbm; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.supplier_document
    ADD CONSTRAINT fk8xif12vi5y82ctc45iiayfvbm FOREIGN KEY (document_type_id) REFERENCES public.supplier_document_type(id);


--
-- Name: human_resource_payroll_contribution fk928jjx2c114ufltqpi0rvkbqr; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_contribution
    ADD CONSTRAINT fk928jjx2c114ufltqpi0rvkbqr FOREIGN KEY (pay_component_id) REFERENCES public.human_resource_payroll_pay_component(id);


--
-- Name: human_resource_employee fk97cpi452v727vdt8547uebwot; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_employee
    ADD CONSTRAINT fk97cpi452v727vdt8547uebwot FOREIGN KEY (applicant_id) REFERENCES public.recruitment_applicant_detail(id);


--
-- Name: human_resource_payroll_item fk98i9lmr9dm1ftqvrej5xq8yse; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_item
    ADD CONSTRAINT fk98i9lmr9dm1ftqvrej5xq8yse FOREIGN KEY (pay_component_id) REFERENCES public.human_resource_payroll_pay_component(id);


--
-- Name: ebmexceptional_circumstance fk98o9otmimgxgorxpp8prqojp8; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmexceptional_circumstance
    ADD CONSTRAINT fk98o9otmimgxgorxpp8prqojp8 FOREIGN KEY (student_id) REFERENCES public.admission_student(id);


--
-- Name: human_resource_leave_balance fk9ltso9gxoo7xj2plctw3w8kim; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_balance
    ADD CONSTRAINT fk9ltso9gxoo7xj2plctw3w8kim FOREIGN KEY (employee_id) REFERENCES public.human_resource_employee(id);


--
-- Name: recruitment_approval_stage_history fk9o48ke1ngm6sbpqcqafk0ykfc; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_approval_stage_history
    ADD CONSTRAINT fk9o48ke1ngm6sbpqcqafk0ykfc FOREIGN KEY (stage_id) REFERENCES public.recruitment_applicant_approval_stage(id);


--
-- Name: human_resource_sub_department fk9png7lgpgfxwb4p5n9n5yyo4f; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_sub_department
    ADD CONSTRAINT fk9png7lgpgfxwb4p5n9n5yyo4f FOREIGN KEY (department_id) REFERENCES public.human_resource_department(id);


--
-- Name: library_book_reviews fkaar3vanyql0lkmevn70hy8cc7; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.library_book_reviews
    ADD CONSTRAINT fkaar3vanyql0lkmevn70hy8cc7 FOREIGN KEY (user_id) REFERENCES public.users(id);


--
-- Name: human_resource_leave_type_applicant_stage_history fkaf6frakv23v3tm95ii9i8k33t; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_type_applicant_stage_history
    ADD CONSTRAINT fkaf6frakv23v3tm95ii9i8k33t FOREIGN KEY (human_resource_leave_type_applicant_stage_id) REFERENCES public.human_resource_leave_type_applicant_stage(id);


--
-- Name: human_resource_payroll_pay_rate_employee fkafwgnu1ejxnj4e6rygk76stjn; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_pay_rate_employee
    ADD CONSTRAINT fkafwgnu1ejxnj4e6rygk76stjn FOREIGN KEY (human_resource_payroll_pay_rate_id) REFERENCES public.human_resource_payroll_pay_rate(id);


--
-- Name: human_resource_leave_extension fkark5b67mjyarcxuvn2seoypvd; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_extension
    ADD CONSTRAINT fkark5b67mjyarcxuvn2seoypvd FOREIGN KEY (original_leave_id) REFERENCES public.human_resource_leave_application(id);


--
-- Name: recruitment_applicant_job_vacant_stage_history fkav0xj6m6uhafup9541oggh953; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_job_vacant_stage_history
    ADD CONSTRAINT fkav0xj6m6uhafup9541oggh953 FOREIGN KEY (history_id) REFERENCES public.recruitment_approval_stage_history(id);


--
-- Name: ebmexamination_board_meeting fkaw6i6vqpx74wbwgukkgbhpvl; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmexamination_board_meeting
    ADD CONSTRAINT fkaw6i6vqpx74wbwgukkgbhpvl FOREIGN KEY (chairperson_id) REFERENCES public.users(id);


--
-- Name: human_resource_payroll_deduction fkb2pcfnrlbk23xdb1p96kbsrs6; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_deduction
    ADD CONSTRAINT fkb2pcfnrlbk23xdb1p96kbsrs6 FOREIGN KEY (pay_component_id) REFERENCES public.human_resource_payroll_pay_component(id);


--
-- Name: human_resource_leave_application fkb3ihbxhti47y1og4mstiqnd6l; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_application
    ADD CONSTRAINT fkb3ihbxhti47y1og4mstiqnd6l FOREIGN KEY (leave_type_id) REFERENCES public.human_resource_leave_type(id);


--
-- Name: response_answer_option fkb7rrj5snqm8yaahe8r5oguxm5; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.response_answer_option
    ADD CONSTRAINT fkb7rrj5snqm8yaahe8r5oguxm5 FOREIGN KEY (survey_response_answer_id) REFERENCES public.human_resource_engagement_survey_response_answer(id);


--
-- Name: human_resource_leave_type_applicant_stage fkbd6oypf2ickk87kslfrvuf58p; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_type_applicant_stage
    ADD CONSTRAINT fkbd6oypf2ickk87kslfrvuf58p FOREIGN KEY (application_id) REFERENCES public.human_resource_leave_application(id);


--
-- Name: exam_management_option fkbf4a64qj3ip18lyp4uhmokamy; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.exam_management_option
    ADD CONSTRAINT fkbf4a64qj3ip18lyp4uhmokamy FOREIGN KEY (question_id) REFERENCES public.exam_management_question(id);


--
-- Name: human_resource_engagement_answer_category_option fkbin20vbj93omrlhgoor4hjgjb; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_engagement_answer_category_option
    ADD CONSTRAINT fkbin20vbj93omrlhgoor4hjgjb FOREIGN KEY (answer_category_id) REFERENCES public.human_resource_engagement_answer_category(id);


--
-- Name: projects_milestones fkbiwu404lxyjcdoaj26d3pb8dl; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.projects_milestones
    ADD CONSTRAINT fkbiwu404lxyjcdoaj26d3pb8dl FOREIGN KEY (project_id) REFERENCES public.projects_details(id);


--
-- Name: human_resource_payroll_item fkbxkqnf3sy8h4teskian2qm2q1; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_item
    ADD CONSTRAINT fkbxkqnf3sy8h4teskian2qm2q1 FOREIGN KEY (payslip_id) REFERENCES public.human_resource_payroll_payslip(id);


--
-- Name: users fkc5icd60olncfhd1gmfxe0yg9p; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT fkc5icd60olncfhd1gmfxe0yg9p FOREIGN KEY (campus_id) REFERENCES public.campus(id);


--
-- Name: ebmstudent_result fkc80r0povha4s1pvne40ab45m3; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmstudent_result
    ADD CONSTRAINT fkc80r0povha4s1pvne40ab45m3 FOREIGN KEY (semester_id) REFERENCES public.admission_semester(id);


--
-- Name: human_resorce_employment_history fkcc5ygdmhmkqynlaatcbjorhm3; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resorce_employment_history
    ADD CONSTRAINT fkcc5ygdmhmkqynlaatcbjorhm3 FOREIGN KEY (human_resource_employee_id) REFERENCES public.human_resource_employee(id);


--
-- Name: human_resource_leave_balance fkcljfunsqq6vij04rass0iwo7; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_balance
    ADD CONSTRAINT fkcljfunsqq6vij04rass0iwo7 FOREIGN KEY (leave_type_id) REFERENCES public.human_resource_leave_type(id);


--
-- Name: human_resource_leave_application fkcoujrhtsnecu5alaxm1yrm8a5; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_application
    ADD CONSTRAINT fkcoujrhtsnecu5alaxm1yrm8a5 FOREIGN KEY (employee_id) REFERENCES public.human_resource_employee(id);


--
-- Name: inventory_sales_order fkct463gmv11bpyi3dp5p1bs272; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_sales_order
    ADD CONSTRAINT fkct463gmv11bpyi3dp5p1bs272 FOREIGN KEY (customer_id) REFERENCES public.inventory_customer(id);


--
-- Name: human_resource_employee_next_of_keen fkcvduwmopvaer6qq7lawo7j76a; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_employee_next_of_keen
    ADD CONSTRAINT fkcvduwmopvaer6qq7lawo7j76a FOREIGN KEY (employee_id) REFERENCES public.human_resource_employee(id);


--
-- Name: human_resource_leave_accrual fkcybx66dcydg6nwceqkf01bg15; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_accrual
    ADD CONSTRAINT fkcybx66dcydg6nwceqkf01bg15 FOREIGN KEY (employee_id) REFERENCES public.human_resource_employee(id);


--
-- Name: ebmmodule_mark_submission fkcyr7mf3poc7bi8ccqp9mqp9ma; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmmodule_mark_submission
    ADD CONSTRAINT fkcyr7mf3poc7bi8ccqp9mqp9ma FOREIGN KEY (module_id) REFERENCES public.curriculum_course(id);


--
-- Name: book_categories fkd5ct3ex43d6pmvk37b9h6oln3; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.book_categories
    ADD CONSTRAINT fkd5ct3ex43d6pmvk37b9h6oln3 FOREIGN KEY (book_id) REFERENCES public.library_book(id);


--
-- Name: library_borrowing_record fkd8pdmbbyivn9ptn6t12riq5un; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.library_borrowing_record
    ADD CONSTRAINT fkd8pdmbbyivn9ptn6t12riq5un FOREIGN KEY (book_id) REFERENCES public.library_book(id);


--
-- Name: inventory_transaction fkdcdlhvvrk1b1a2163ajxvykhg; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_transaction
    ADD CONSTRAINT fkdcdlhvvrk1b1a2163ajxvykhg FOREIGN KEY (product_id) REFERENCES public.inventory_product(id);


--
-- Name: employee_contributions fkdnjj6488pw0sh4ntfpl2qs272; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.employee_contributions
    ADD CONSTRAINT fkdnjj6488pw0sh4ntfpl2qs272 FOREIGN KEY (employee_id) REFERENCES public.human_resource_employee(id);


--
-- Name: human_resource_leave_approval_stage_history fkdoppvhibeb5o7wa8voqcidnxn; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_approval_stage_history
    ADD CONSTRAINT fkdoppvhibeb5o7wa8voqcidnxn FOREIGN KEY (stage_approver_id) REFERENCES public.human_resource_leave_stage_approver(id);


--
-- Name: human_resource_engagement_question fkdqdfbr39jtccdmckhpkhy8h5j; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_engagement_question
    ADD CONSTRAINT fkdqdfbr39jtccdmckhpkhy8h5j FOREIGN KEY (section_id) REFERENCES public.human_resource_engagement_section(id);


--
-- Name: admission_stage_approver_employee fkdtm9velng3gjq59s8urrmtcph; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admission_stage_approver_employee
    ADD CONSTRAINT fkdtm9velng3gjq59s8urrmtcph FOREIGN KEY (employee_id) REFERENCES public.human_resource_employee(id);


--
-- Name: human_resource_payroll_item fke6nkpyg6r6db59wi3xxfsdu30; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_item
    ADD CONSTRAINT fke6nkpyg6r6db59wi3xxfsdu30 FOREIGN KEY (employee_id) REFERENCES public.human_resource_employee(id);


--
-- Name: human_resource_department fke7hlncylm7xjurwk7gimuwkem; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_department
    ADD CONSTRAINT fke7hlncylm7xjurwk7gimuwkem FOREIGN KEY (department_head_id) REFERENCES public.human_resource_employee(id);


--
-- Name: curriculum_course_resource fken5y5d91y06c8lebglh706cc3; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_course_resource
    ADD CONSTRAINT fken5y5d91y06c8lebglh706cc3 FOREIGN KEY (curriculum_course_id) REFERENCES public.curriculum_course(id);


--
-- Name: library_reservation fkeyymm9d37n8hkppqfg8vm24pi; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.library_reservation
    ADD CONSTRAINT fkeyymm9d37n8hkppqfg8vm24pi FOREIGN KEY (user_id) REFERENCES public.users(id);


--
-- Name: supplier_document fkf59wi0nehpwgu55vdapxjtr29; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.supplier_document
    ADD CONSTRAINT fkf59wi0nehpwgu55vdapxjtr29 FOREIGN KEY (supplier_id) REFERENCES public.supplier(id);


--
-- Name: curriculum_course_section fkf68pg6fnytspn5exof4d1xnhy; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_course_section
    ADD CONSTRAINT fkf68pg6fnytspn5exof4d1xnhy FOREIGN KEY (curriculum_program_id) REFERENCES public.curriculum_program(id);


--
-- Name: inventory_sales_order_ordered_items fkf6rubo5agxo2bd0aniq3co0pr; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_sales_order_ordered_items
    ADD CONSTRAINT fkf6rubo5agxo2bd0aniq3co0pr FOREIGN KEY (ordered_items_id) REFERENCES public.inventory_product(id);


--
-- Name: recruitment_applicant_interview fkf7n41ltrruud2fm7jc2jvfapu; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_interview
    ADD CONSTRAINT fkf7n41ltrruud2fm7jc2jvfapu FOREIGN KEY (employee_id) REFERENCES public.human_resource_employee(id);


--
-- Name: meeting_attendees fkfapu7fhqlx2sco8y1kcvbi9ju; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.meeting_attendees
    ADD CONSTRAINT fkfapu7fhqlx2sco8y1kcvbi9ju FOREIGN KEY (meeting_id) REFERENCES public.ebmexamination_board_meeting(id);


--
-- Name: human_resource_time_management fkfaqfvvbonxl1xh4cafmtuiegu; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_time_management
    ADD CONSTRAINT fkfaqfvvbonxl1xh4cafmtuiegu FOREIGN KEY (employee_id) REFERENCES public.human_resource_employee(id);


--
-- Name: exam_management_exam fkfb2pc1tdwr98helby1ykqqpy; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.exam_management_exam
    ADD CONSTRAINT fkfb2pc1tdwr98helby1ykqqpy FOREIGN KEY (course_id) REFERENCES public.curriculum_course(id);


--
-- Name: exam_management_exam_attempt fkfjafi7cbxnr9ems5p829opeaq; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.exam_management_exam_attempt
    ADD CONSTRAINT fkfjafi7cbxnr9ems5p829opeaq FOREIGN KEY (student_id) REFERENCES public.admission_student(id);


--
-- Name: human_resource_payroll_contribution fkfm1dwg30eweaj7mo9bpk5kex4; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_contribution
    ADD CONSTRAINT fkfm1dwg30eweaj7mo9bpk5kex4 FOREIGN KEY (employee_id) REFERENCES public.human_resource_employee(id);


--
-- Name: inventory_transaction fkg2lvgvanpu8lf0w8tm5gojonr; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_transaction
    ADD CONSTRAINT fkg2lvgvanpu8lf0w8tm5gojonr FOREIGN KEY (purchase_order_reference_id) REFERENCES public.inventory_purchase_order(id);


--
-- Name: users fkg7i7ko66frrhm6wrdx7vf1jsm; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT fkg7i7ko66frrhm6wrdx7vf1jsm FOREIGN KEY (user_group_id) REFERENCES public.user_group(id);


--
-- Name: admission_stage_history fkg8f1r9epfehlpuf1bfsf7qsxk; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admission_stage_history
    ADD CONSTRAINT fkg8f1r9epfehlpuf1bfsf7qsxk FOREIGN KEY (student_id) REFERENCES public.admission_student(id);


--
-- Name: ebmappeal fkg8ge56hls1j6ij48v2e8e10nv; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmappeal
    ADD CONSTRAINT fkg8ge56hls1j6ij48v2e8e10nv FOREIGN KEY (original_board_decission_id) REFERENCES public.ebmboard_decision(id);


--
-- Name: curriculum_program fkg8ljfo4f3641bxyy10nhjk2kv; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_program
    ADD CONSTRAINT fkg8ljfo4f3641bxyy10nhjk2kv FOREIGN KEY (curriculum_outcome_id) REFERENCES public.curriculum_outcome(id);


--
-- Name: school_account fkgf8wb51sgj8r1n0w9g5x46k4s; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.school_account
    ADD CONSTRAINT fkgf8wb51sgj8r1n0w9g5x46k4s FOREIGN KEY (institute_id) REFERENCES public.institute(id);


--
-- Name: ebminternal_moderation_report fkggqkv0vcjx015n97t11mwn93v; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebminternal_moderation_report
    ADD CONSTRAINT fkggqkv0vcjx015n97t11mwn93v FOREIGN KEY (moderator_id) REFERENCES public.users(id);


--
-- Name: user_authority fkgvxjs381k6f48d5d2yi11uh89; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.user_authority
    ADD CONSTRAINT fkgvxjs381k6f48d5d2yi11uh89 FOREIGN KEY (authority_id) REFERENCES public.authority(id);


--
-- Name: library_reservation fkgwgr31tsoxl13mmc92xo66tqd; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.library_reservation
    ADD CONSTRAINT fkgwgr31tsoxl13mmc92xo66tqd FOREIGN KEY (book_id) REFERENCES public.library_book(id);


--
-- Name: human_resource_payroll_pay_rate fkh6155ivwwupgklv77cqbujif8; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_pay_rate
    ADD CONSTRAINT fkh6155ivwwupgklv77cqbujif8 FOREIGN KEY (pay_period_id) REFERENCES public.human_resource_payroll_pay_period(id);


--
-- Name: human_resource_employee_document fkh76x3r3p45smovvk26vjb4dh1; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_employee_document
    ADD CONSTRAINT fkh76x3r3p45smovvk26vjb4dh1 FOREIGN KEY (employee_id) REFERENCES public.human_resource_employee(id);


--
-- Name: recruitment_approval_stage_history fkhbju050osf4vd847siw5dflrh; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_approval_stage_history
    ADD CONSTRAINT fkhbju050osf4vd847siw5dflrh FOREIGN KEY (vacant_id) REFERENCES public.recruitment_job_vacant(id);


--
-- Name: recruitment_applicant_certificates fkheh8if67w8qyf9mpt52neptcy; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_certificates
    ADD CONSTRAINT fkheh8if67w8qyf9mpt52neptcy FOREIGN KEY (applicant_id) REFERENCES public.recruitment_applicant_detail(id);


--
-- Name: recruitment_approval_stage_history fkhfg2upxhdmbbo01lgcvdo0lap; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_approval_stage_history
    ADD CONSTRAINT fkhfg2upxhdmbbo01lgcvdo0lap FOREIGN KEY (applicant_id) REFERENCES public.recruitment_applicant_detail(id);


--
-- Name: user_authority fkhi46vu7680y1hwvmnnuh4cybx; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.user_authority
    ADD CONSTRAINT fkhi46vu7680y1hwvmnnuh4cybx FOREIGN KEY (user_id) REFERENCES public.users(id);


--
-- Name: curriculum_course fkhnr1xoy4kdmc5saorahxgbufe; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_course
    ADD CONSTRAINT fkhnr1xoy4kdmc5saorahxgbufe FOREIGN KEY (instructor_id) REFERENCES public.human_resource_employee(id);


--
-- Name: human_resource_leave_ledger fkhqsvvde0okxavk5p8u6wnp450; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_ledger
    ADD CONSTRAINT fkhqsvvde0okxavk5p8u6wnp450 FOREIGN KEY (leave_type_id) REFERENCES public.human_resource_leave_type(id);


--
-- Name: ebmmodule_mark_submission fkhrsk4jwb19gqgob09uu3q8qcc; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmmodule_mark_submission
    ADD CONSTRAINT fkhrsk4jwb19gqgob09uu3q8qcc FOREIGN KEY (student_id) REFERENCES public.admission_student(id);


--
-- Name: inventory_transaction fkhsd6n0x8ak2755gbt05hb1u86; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_transaction
    ADD CONSTRAINT fkhsd6n0x8ak2755gbt05hb1u86 FOREIGN KEY (dest_warehouse_id) REFERENCES public.inventory_warehouse(id);


--
-- Name: employee_deductions fki9cbkoowwhr8jxa7akcgse5sv; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.employee_deductions
    ADD CONSTRAINT fki9cbkoowwhr8jxa7akcgse5sv FOREIGN KEY (deduction_id) REFERENCES public.human_resource_payroll_deduction(id);


--
-- Name: student_progression fkibdlmx5iksfo2gxdwh3o3hbu5; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.student_progression
    ADD CONSTRAINT fkibdlmx5iksfo2gxdwh3o3hbu5 FOREIGN KEY (academic_year_id) REFERENCES public.admission_academic_year(id);


--
-- Name: recruitment_applicant_job_vacant_stage fkiexol2v0dwboaiem6rbofe2oo; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_job_vacant_stage
    ADD CONSTRAINT fkiexol2v0dwboaiem6rbofe2oo FOREIGN KEY (vacant_id) REFERENCES public.recruitment_job_vacant(id);


--
-- Name: recruitment_applicant_interview fkiil69anii89l0jm019ommjso0; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_interview
    ADD CONSTRAINT fkiil69anii89l0jm019ommjso0 FOREIGN KEY (applicant_id) REFERENCES public.recruitment_applicant_detail(id);


--
-- Name: recruitment_applicant_job_vacant_stage fkijkj3156s3g4c7kgabln0cobr; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_job_vacant_stage
    ADD CONSTRAINT fkijkj3156s3g4c7kgabln0cobr FOREIGN KEY (stage_id) REFERENCES public.recruitment_applicant_approval_stage(id);


--
-- Name: curriculum_outcome fkisrmvf93o4qx7s7iaosybc9c6; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_outcome
    ADD CONSTRAINT fkisrmvf93o4qx7s7iaosybc9c6 FOREIGN KEY (grading_id) REFERENCES public.curriculum_grading_criteria(id);


--
-- Name: human_resource_designation fkiv4x74ijyleg24liqavbs2sds; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_designation
    ADD CONSTRAINT fkiv4x74ijyleg24liqavbs2sds FOREIGN KEY (grade_id) REFERENCES public.human_resource_employee_grade(id);


--
-- Name: ebmboard_decision fkiy36hlxet2hrmf4rldcdl9c62; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmboard_decision
    ADD CONSTRAINT fkiy36hlxet2hrmf4rldcdl9c62 FOREIGN KEY (course_id) REFERENCES public.curriculum_course(id);


--
-- Name: human_resorce_employment_history fkiy5jiysgbrfjpnitvq7gkmaw2; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resorce_employment_history
    ADD CONSTRAINT fkiy5jiysgbrfjpnitvq7gkmaw2 FOREIGN KEY (designation_id) REFERENCES public.human_resource_designation(id);


--
-- Name: ebmacademic_misconduct_case fkj1u2ndc5hdlri50el5w3xbdf2; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmacademic_misconduct_case
    ADD CONSTRAINT fkj1u2ndc5hdlri50el5w3xbdf2 FOREIGN KEY (reported_by_id) REFERENCES public.users(id);


--
-- Name: human_resource_leave_approval_stage_history fkj7aynqbagjw5heibfummxd5qq; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_approval_stage_history
    ADD CONSTRAINT fkj7aynqbagjw5heibfummxd5qq FOREIGN KEY (leave_application_id) REFERENCES public.human_resource_leave_application(id);


--
-- Name: token fkj8rfw4x0wjjyibfqq566j4qng; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.token
    ADD CONSTRAINT fkj8rfw4x0wjjyibfqq566j4qng FOREIGN KEY (user_id) REFERENCES public.users(id);


--
-- Name: inventory_stock_adjustment fkjctw5mj41sndn9w55xx8sqoti; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_stock_adjustment
    ADD CONSTRAINT fkjctw5mj41sndn9w55xx8sqoti FOREIGN KEY (warehouse_id) REFERENCES public.inventory_warehouse(id);


--
-- Name: recruitment_applicant_skill fkjr8t20ghh5ah6safqymtcqao2; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_skill
    ADD CONSTRAINT fkjr8t20ghh5ah6safqymtcqao2 FOREIGN KEY (applicant_id) REFERENCES public.recruitment_applicant_detail(id);


--
-- Name: campus fkjs35b5oa9esa45j5x6be0a8sa; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.campus
    ADD CONSTRAINT fkjs35b5oa9esa45j5x6be0a8sa FOREIGN KEY (institute_id) REFERENCES public.institute(id);


--
-- Name: recruitment_job_vacant fkjs9816uo0b787cc4upvhbhisa; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_job_vacant
    ADD CONSTRAINT fkjs9816uo0b787cc4upvhbhisa FOREIGN KEY (designation_id) REFERENCES public.human_resource_designation(id);


--
-- Name: ebmstudent_result fkjwqqdlqyt8936pcowysvvff0d; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmstudent_result
    ADD CONSTRAINT fkjwqqdlqyt8936pcowysvvff0d FOREIGN KEY (curriculum_course_id) REFERENCES public.curriculum_course(id);


--
-- Name: admission_student_next_of_keen fkjy4s1h1atams98cn5finx2gbp; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admission_student_next_of_keen
    ADD CONSTRAINT fkjy4s1h1atams98cn5finx2gbp FOREIGN KEY (student_id) REFERENCES public.admission_student(id);


--
-- Name: ebmstudent_result fkk5aq35x6mm7hjqqm6wolr2piq; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmstudent_result
    ADD CONSTRAINT fkk5aq35x6mm7hjqqm6wolr2piq FOREIGN KEY (student_id) REFERENCES public.admission_student(id);


--
-- Name: human_resource_employee_dependant fkk9vuun0xdkwe2qfhoep2drysx; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_employee_dependant
    ADD CONSTRAINT fkk9vuun0xdkwe2qfhoep2drysx FOREIGN KEY (employee_id) REFERENCES public.human_resource_employee(id);


--
-- Name: exam_management_student_answer fkkgstn6bg9lvgcfp9jwybfvd78; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.exam_management_student_answer
    ADD CONSTRAINT fkkgstn6bg9lvgcfp9jwybfvd78 FOREIGN KEY (exam_attempt_id) REFERENCES public.exam_management_exam_attempt(id);


--
-- Name: human_resource_leave_approval_stage_history fkkjeasjiq6o06rp6id89bdrsfh; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_approval_stage_history
    ADD CONSTRAINT fkkjeasjiq6o06rp6id89bdrsfh FOREIGN KEY (leave_approval_stage_id) REFERENCES public.human_resource_leave_approval_stage(id);


--
-- Name: projects_milestones_milestones fkklst9vwk7hiab3os6nr8hb65v; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.projects_milestones_milestones
    ADD CONSTRAINT fkklst9vwk7hiab3os6nr8hb65v FOREIGN KEY (projects_milestones_id) REFERENCES public.projects_milestones(id);


--
-- Name: exam_management_question fkkunp9enw85f5u0epo7op3t1m2; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.exam_management_question
    ADD CONSTRAINT fkkunp9enw85f5u0epo7op3t1m2 FOREIGN KEY (exam_id) REFERENCES public.exam_management_exam(id);


--
-- Name: human_resource_section fkl2p3lgcs8nsog3h2shg97gwgi; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_section
    ADD CONSTRAINT fkl2p3lgcs8nsog3h2shg97gwgi FOREIGN KEY (sub_department_id) REFERENCES public.human_resource_sub_department(id);


--
-- Name: human_resource_engagement_question fkl44n45hljhsiqqvtom6kd31dk; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_engagement_question
    ADD CONSTRAINT fkl44n45hljhsiqqvtom6kd31dk FOREIGN KEY (answer_category_id) REFERENCES public.human_resource_engagement_answer_category(id);


--
-- Name: admission_academic_year_semester fkl6q7krprbv6obopy094xu0ndi; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admission_academic_year_semester
    ADD CONSTRAINT fkl6q7krprbv6obopy094xu0ndi FOREIGN KEY (semester_id) REFERENCES public.admission_semester(id);


--
-- Name: recruitment_applicant_education fklcqftsggewaiwistmsrebluf7; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_education
    ADD CONSTRAINT fklcqftsggewaiwistmsrebluf7 FOREIGN KEY (applicant_id) REFERENCES public.recruitment_applicant_detail(id);


--
-- Name: projects_issues fkldenbmyja37ftl9ea2qnr0ury; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.projects_issues
    ADD CONSTRAINT fkldenbmyja37ftl9ea2qnr0ury FOREIGN KEY (project_id) REFERENCES public.projects_details(id);


--
-- Name: ebmexternal_examiner_report fkliqlas7vqnxqyql3uakxex9qg; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmexternal_examiner_report
    ADD CONSTRAINT fkliqlas7vqnxqyql3uakxex9qg FOREIGN KEY (curriculum_course_id) REFERENCES public.curriculum_course(id);


--
-- Name: inventory_sales_order_ordered_items fklk89urnyckndj751nnk0q7u0c; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_sales_order_ordered_items
    ADD CONSTRAINT fklk89urnyckndj751nnk0q7u0c FOREIGN KEY (inventory_sales_order_id) REFERENCES public.inventory_sales_order(id);


--
-- Name: human_resource_payroll_time_off fkllb4d257ftiomq6yic1s78gd; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_time_off
    ADD CONSTRAINT fkllb4d257ftiomq6yic1s78gd FOREIGN KEY (employee_id) REFERENCES public.human_resource_employee(id);


--
-- Name: human_resource_leave_carry_over fklq2o8yf0up9fp23cmskp4q9gc; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_carry_over
    ADD CONSTRAINT fklq2o8yf0up9fp23cmskp4q9gc FOREIGN KEY (leave_type_id) REFERENCES public.human_resource_leave_type(id);


--
-- Name: recruitment_job_vacant fklxch59lue3015ljy89ifnxbmv; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_job_vacant
    ADD CONSTRAINT fklxch59lue3015ljy89ifnxbmv FOREIGN KEY (sub_department_id) REFERENCES public.human_resource_sub_department(id);


--
-- Name: employee_deductions fkm06crdegr81gobm8dq0k9en6o; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.employee_deductions
    ADD CONSTRAINT fkm06crdegr81gobm8dq0k9en6o FOREIGN KEY (employee_id) REFERENCES public.human_resource_employee(id);


--
-- Name: curriculum_outcome fkm15etby0hh1963yosl7xjfwr2; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_outcome
    ADD CONSTRAINT fkm15etby0hh1963yosl7xjfwr2 FOREIGN KEY (category_id) REFERENCES public.curriculum_category(id);


--
-- Name: holidays fkmecdsdd70k8j5udr2grnjsak7; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.holidays
    ADD CONSTRAINT fkmecdsdd70k8j5udr2grnjsak7 FOREIGN KEY (definition_id) REFERENCES public.holiday_definitions(id);


--
-- Name: authority_route fkmr75f7nf3xhbvh2psrwkg46uc; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.authority_route
    ADD CONSTRAINT fkmr75f7nf3xhbvh2psrwkg46uc FOREIGN KEY (authority_id) REFERENCES public.authority(id);


--
-- Name: human_resource_employee fkms85ph0qoolh3srioachi9f3h; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_employee
    ADD CONSTRAINT fkms85ph0qoolh3srioachi9f3h FOREIGN KEY (position_id) REFERENCES public.human_resource_designation(id);


--
-- Name: human_resource_leave_type_documentation_requirements fkmyaxt3hlww6afk9os3ml3ktr5; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_type_documentation_requirements
    ADD CONSTRAINT fkmyaxt3hlww6afk9os3ml3ktr5 FOREIGN KEY (documentation_requirements_id) REFERENCES public.human_resource_leave_attachment_type(id);


--
-- Name: recruitment_applicant_interview fkn587ywpxk3inliwicbt5i6c61; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_interview
    ADD CONSTRAINT fkn587ywpxk3inliwicbt5i6c61 FOREIGN KEY (vacant_id) REFERENCES public.recruitment_job_vacant(id);


--
-- Name: role_authorities fkn8dif8lobyoe1juv6v5b1fag1; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.role_authorities
    ADD CONSTRAINT fkn8dif8lobyoe1juv6v5b1fag1 FOREIGN KEY (authority_id) REFERENCES public.authority(id);


--
-- Name: projects_issues_issue fknbsr6h3uxcyxfs3uedp20vix0; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.projects_issues_issue
    ADD CONSTRAINT fknbsr6h3uxcyxfs3uedp20vix0 FOREIGN KEY (projects_issues_id) REFERENCES public.projects_issues(id);


--
-- Name: recruitment_applicant_job_vacant_stage_history fknkrw76088uklep4rtrel33gp8; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_applicant_job_vacant_stage_history
    ADD CONSTRAINT fknkrw76088uklep4rtrel33gp8 FOREIGN KEY (recruitment_applicant_job_vacant_stage_id) REFERENCES public.recruitment_applicant_job_vacant_stage(id);


--
-- Name: human_resource_payroll_payslip fknrsxw4y4o9fcfspxrhalmyeyc; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_payslip
    ADD CONSTRAINT fknrsxw4y4o9fcfspxrhalmyeyc FOREIGN KEY (employee_id) REFERENCES public.human_resource_employee(id);


--
-- Name: inventory_stock_count fknu5os2ofcd4gw9s30nwhrqlb3; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_stock_count
    ADD CONSTRAINT fknu5os2ofcd4gw9s30nwhrqlb3 FOREIGN KEY (product_id) REFERENCES public.inventory_product(id);


--
-- Name: inventory_valuation fknwhgy3a1fwgnnfb3ehlqj65au; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_valuation
    ADD CONSTRAINT fknwhgy3a1fwgnnfb3ehlqj65au FOREIGN KEY (product_id) REFERENCES public.inventory_product(id);


--
-- Name: elibrary_digital_file fknyjwdu3ccs5p2klt7j4f9g2ln; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.elibrary_digital_file
    ADD CONSTRAINT fknyjwdu3ccs5p2klt7j4f9g2ln FOREIGN KEY (book_id) REFERENCES public.library_book(id);


--
-- Name: curriculum_course_section_employee fko0cbc5mcknj9ffi6ec8wwh7ae; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_course_section_employee
    ADD CONSTRAINT fko0cbc5mcknj9ffi6ec8wwh7ae FOREIGN KEY (employee_id) REFERENCES public.human_resource_employee(id);


--
-- Name: ebmmodule_mark_submission fko1oel7k1vfufrqc60w3e0aesu; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmmodule_mark_submission
    ADD CONSTRAINT fko1oel7k1vfufrqc60w3e0aesu FOREIGN KEY (examiner_id) REFERENCES public.users(id);


--
-- Name: ebmboard_decision fko2jfwisg39stabfvu7o7vu30f; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmboard_decision
    ADD CONSTRAINT fko2jfwisg39stabfvu7o7vu30f FOREIGN KEY (meeting_id) REFERENCES public.ebmexamination_board_meeting(id);


--
-- Name: ebmstudent_result fkody8opwllqrp5i6saqm92duph; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmstudent_result
    ADD CONSTRAINT fkody8opwllqrp5i6saqm92duph FOREIGN KEY (board_decision_id) REFERENCES public.ebmboard_decision(id);


--
-- Name: group_authority fkohyn351gxdagxmq9jbhwwrrk4; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.group_authority
    ADD CONSTRAINT fkohyn351gxdagxmq9jbhwwrrk4 FOREIGN KEY (authority_id) REFERENCES public.authority(id);


--
-- Name: human_resource_leave_approval_stage_history fkolstkhbiefhndcuoqj8wnwbo7; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_approval_stage_history
    ADD CONSTRAINT fkolstkhbiefhndcuoqj8wnwbo7 FOREIGN KEY (leave_type_id) REFERENCES public.human_resource_leave_type(id);


--
-- Name: library_fine fkoudctc35ehguhbvnd88x69yrx; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.library_fine
    ADD CONSTRAINT fkoudctc35ehguhbvnd88x69yrx FOREIGN KEY (borrowing_record_id) REFERENCES public.library_borrowing_record(id);


--
-- Name: survey_section fkp4v96b34e5jg8sqsqx52tlsns; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.survey_section
    ADD CONSTRAINT fkp4v96b34e5jg8sqsqx52tlsns FOREIGN KEY (survey_id) REFERENCES public.human_resource_engagement_survey(id);


--
-- Name: exam_management_student_answer fkp60nneknn7xb03jfe9nuyvq60; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.exam_management_student_answer
    ADD CONSTRAINT fkp60nneknn7xb03jfe9nuyvq60 FOREIGN KEY (selected_option_id) REFERENCES public.exam_management_option(id);


--
-- Name: human_resource_employee fkpnstnw8f3k7g8k5kuon49sf36; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_employee
    ADD CONSTRAINT fkpnstnw8f3k7g8k5kuon49sf36 FOREIGN KEY (sub_department_id) REFERENCES public.human_resource_sub_department(id);


--
-- Name: human_resource_leave_application fkpsnvneerj4nunam445mknyvnq; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_application
    ADD CONSTRAINT fkpsnvneerj4nunam445mknyvnq FOREIGN KEY (stage_id) REFERENCES public.human_resource_leave_approval_stage(id);


--
-- Name: human_resource_leave_calendar fkpssrja2tttiom8bckd0v64r6m; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_calendar
    ADD CONSTRAINT fkpssrja2tttiom8bckd0v64r6m FOREIGN KEY (leave_type_id) REFERENCES public.human_resource_leave_type(id);


--
-- Name: human_resource_payroll_pay_grade fkptnjgb2dl1y7wjknv24lf6502; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_pay_grade
    ADD CONSTRAINT fkptnjgb2dl1y7wjknv24lf6502 FOREIGN KEY (pay_grade_name_id) REFERENCES public.human_resource_employee_grade(id);


--
-- Name: human_resource_payroll_pay_rate fkq17t4l4bslgh4171vogvl5fog; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_pay_rate
    ADD CONSTRAINT fkq17t4l4bslgh4171vogvl5fog FOREIGN KEY (system_currency_id) REFERENCES public.system_currency(id);


--
-- Name: human_resource_engagement_analysis_result fkq5w699jsvvi25k1yabxo709o2; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_engagement_analysis_result
    ADD CONSTRAINT fkq5w699jsvvi25k1yabxo709o2 FOREIGN KEY (survey_id) REFERENCES public.human_resource_engagement_survey(id);


--
-- Name: human_resource_payroll_payslip fkqcmq8kqdbg2ok2ugca6lcb4dm; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_payslip
    ADD CONSTRAINT fkqcmq8kqdbg2ok2ugca6lcb4dm FOREIGN KEY (payroll_id) REFERENCES public.human_resource_payroll(id);


--
-- Name: human_resource_leave_stage_approver fkqflpjle5d7deb3dqdwe6dysmr; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_stage_approver
    ADD CONSTRAINT fkqflpjle5d7deb3dqdwe6dysmr FOREIGN KEY (approver_id) REFERENCES public.human_resource_employee(id);


--
-- Name: group_authority fkqmlgwk8jpvyweog478upfgdio; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.group_authority
    ADD CONSTRAINT fkqmlgwk8jpvyweog478upfgdio FOREIGN KEY (user_group_id) REFERENCES public.user_group(id);


--
-- Name: recruitment_job_vacant fkqrpc33bsu484ja9ps6usv75xt; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recruitment_job_vacant
    ADD CONSTRAINT fkqrpc33bsu484ja9ps6usv75xt FOREIGN KEY (section_id) REFERENCES public.human_resource_section(id);


--
-- Name: human_resource_leave_type_documentation_requirements fkr781a34yoqfydgu3sb31wknt2; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_type_documentation_requirements
    ADD CONSTRAINT fkr781a34yoqfydgu3sb31wknt2 FOREIGN KEY (human_resource_leave_type_id) REFERENCES public.human_resource_leave_type(id);


--
-- Name: inventory_purchase_order_ordered_items fkr9unj065dty1u0htpwb37l2ho; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_purchase_order_ordered_items
    ADD CONSTRAINT fkr9unj065dty1u0htpwb37l2ho FOREIGN KEY (ordered_items_id) REFERENCES public.inventory_product(id);


--
-- Name: projects_budget fkrloqiy1284xy05p9xjdhjlm5i; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.projects_budget
    ADD CONSTRAINT fkrloqiy1284xy05p9xjdhjlm5i FOREIGN KEY (project_id) REFERENCES public.projects_details(id);


--
-- Name: authority_route fkrtpaej6wx1pb1maqnyirwbs0b; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.authority_route
    ADD CONSTRAINT fkrtpaej6wx1pb1maqnyirwbs0b FOREIGN KEY (route_id) REFERENCES public.route(id);


--
-- Name: employee_contributions fkru5yqby7rha8p8dtaohr21kf6; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.employee_contributions
    ADD CONSTRAINT fkru5yqby7rha8p8dtaohr21kf6 FOREIGN KEY (contribution_id) REFERENCES public.human_resource_payroll_contribution(id);


--
-- Name: inventory_transaction fkrwacm88bm73qk43brp5m5oo30; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_transaction
    ADD CONSTRAINT fkrwacm88bm73qk43brp5m5oo30 FOREIGN KEY (warehouse_id) REFERENCES public.inventory_warehouse(id);


--
-- Name: human_resource_leave_stage_approver fks1ts7hyq5uwuo41rj6ml21d0u; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_leave_stage_approver
    ADD CONSTRAINT fks1ts7hyq5uwuo41rj6ml21d0u FOREIGN KEY (stage_id) REFERENCES public.human_resource_leave_approval_stage(id);


--
-- Name: human_resource_employee fks28olq22vgq8vo6eg7gcgld5b; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_employee
    ADD CONSTRAINT fks28olq22vgq8vo6eg7gcgld5b FOREIGN KEY (department_id) REFERENCES public.human_resource_department(id);


--
-- Name: library_borrowing_record fks3ig48en7ukx3qals6ys2kj2t; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.library_borrowing_record
    ADD CONSTRAINT fks3ig48en7ukx3qals6ys2kj2t FOREIGN KEY (user_id) REFERENCES public.users(id);


--
-- Name: payment_method fks9qg8p9cy4grgns5vmsywbb37; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.payment_method
    ADD CONSTRAINT fks9qg8p9cy4grgns5vmsywbb37 FOREIGN KEY (system_currency_id) REFERENCES public.system_currency(id);


--
-- Name: curriculum_course_section fksci84jioajjfffah01jlgrmtu; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.curriculum_course_section
    ADD CONSTRAINT fksci84jioajjfffah01jlgrmtu FOREIGN KEY (curriculum_outcome_id) REFERENCES public.curriculum_outcome(id);


--
-- Name: ebmboard_decision fksywcdmy8g3yp8y6xw6eoksnq0; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ebmboard_decision
    ADD CONSTRAINT fksywcdmy8g3yp8y6xw6eoksnq0 FOREIGN KEY (student_id) REFERENCES public.admission_student(id);


--
-- Name: inventory_purchase_order_ordered_items fktaattqw63hklo4ow875pfar2n; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.inventory_purchase_order_ordered_items
    ADD CONSTRAINT fktaattqw63hklo4ow875pfar2n FOREIGN KEY (inventory_purchase_order_id) REFERENCES public.inventory_purchase_order(id);


--
-- Name: human_resource_employee_bank fktaetqk4ex2ogk3l4saopqu6ty; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_employee_bank
    ADD CONSTRAINT fktaetqk4ex2ogk3l4saopqu6ty FOREIGN KEY (employee_id) REFERENCES public.human_resource_employee(id);


--
-- Name: human_resource_payroll_pay_rate_employee fktr1ude2ag179jlrceent3d19g; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.human_resource_payroll_pay_rate_employee
    ADD CONSTRAINT fktr1ude2ag179jlrceent3d19g FOREIGN KEY (employee_id) REFERENCES public.human_resource_employee(id);


--
-- Name: book_categories fkum9ffyv1uejyj6an7xelgrb1; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.book_categories
    ADD CONSTRAINT fkum9ffyv1uejyj6an7xelgrb1 FOREIGN KEY (category_id) REFERENCES public.library_category(id);


--
