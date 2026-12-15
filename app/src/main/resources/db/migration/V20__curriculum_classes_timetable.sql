-- ============================================================================
-- Edupack ERP - V20: Curriculum classes and timetable
-- ============================================================================
-- Completes the Curriculum Management vertical slice used by the Angular
-- class management and timetable screens.
--
-- Rules:
--   * NEVER edit this file once applied.
--   * ddl-auto=validate requires these column names/types to match the entities.
-- ============================================================================

CREATE TABLE IF NOT EXISTS public.curriculum_class (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    name                character varying(255),
    course_id           bigint,
    academic_year_id    bigint,
    semester_id         bigint,
    instructor_id       bigint,
    capacity            integer
);

CREATE INDEX IF NOT EXISTS idx_curriculum_class_course ON public.curriculum_class (course_id);
CREATE INDEX IF NOT EXISTS idx_curriculum_class_academic_year ON public.curriculum_class (academic_year_id);

CREATE TABLE IF NOT EXISTS public.curriculum_timetable (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    curriculum_class_id bigint,
    day_of_week         character varying(20),
    start_time          time without time zone,
    end_time            time without time zone,
    venue               character varying(255)
);

CREATE INDEX IF NOT EXISTS idx_curriculum_timetable_class ON public.curriculum_timetable (curriculum_class_id);
