-- ============================================================================
-- Edupack ERP - V21: Relax curriculum relationship cardinalities
-- ============================================================================
-- Curriculum outcomes may be shared by multiple programmes, courses and
-- sections. Categories and grading criteria may be referenced by multiple
-- outcomes. The original one-to-one mappings created unique constraints that
-- prevented these legitimate many-to-one relationships.
--
-- Rules:
--   * NEVER edit this file once applied.
-- ============================================================================

ALTER TABLE public.curriculum_course
    DROP CONSTRAINT IF EXISTS uk_2m2o99g0bvsp4aa4vcniumqig;

ALTER TABLE public.curriculum_course_section
    DROP CONSTRAINT IF EXISTS uk_4782gtbui6m98b82v69e5p8ax;

ALTER TABLE public.curriculum_course_section
    DROP CONSTRAINT IF EXISTS uk_8fyans8p51akrd1wdkxegwc86;

ALTER TABLE public.curriculum_program
    DROP CONSTRAINT IF EXISTS uk_6h80ox6ksrswf0ks49gd67q33;

ALTER TABLE public.curriculum_outcome
    DROP CONSTRAINT IF EXISTS uk_fxtvl5dvp0ebx71mk1promrra;

ALTER TABLE public.curriculum_outcome
    DROP CONSTRAINT IF EXISTS uk_q8q6doqvy1l84oum7y8o7vlbd;

CREATE INDEX IF NOT EXISTS idx_curriculum_course_outcome
    ON public.curriculum_course (curriculum_outcome_id);

CREATE INDEX IF NOT EXISTS idx_curriculum_course_section_outcome
    ON public.curriculum_course_section (curriculum_outcome_id);

CREATE INDEX IF NOT EXISTS idx_curriculum_course_section_program
    ON public.curriculum_course_section (curriculum_program_id);

CREATE INDEX IF NOT EXISTS idx_curriculum_program_outcome
    ON public.curriculum_program (curriculum_outcome_id);

CREATE INDEX IF NOT EXISTS idx_curriculum_outcome_category
    ON public.curriculum_outcome (category_id);

CREATE INDEX IF NOT EXISTS idx_curriculum_outcome_grading
    ON public.curriculum_outcome (grading_id);
