-- ============================================================================
-- Edupack ERP - V66: Recruitment approvals & selection scheme enhancements
-- ============================================================================
-- 1. Approval stages carry a description (shown in the stage table and in the
--    priority reorder dialog).
-- 2. Selection Scheme becomes a first-class recruitment feature:
--    description, scoring weights (academic / experience / interview),
--    minimum score and status, seeded with linked demo schemes.

ALTER TABLE public.recruitment_applicant_approval_stage
    ADD COLUMN IF NOT EXISTS description character varying(500);

UPDATE public.recruitment_applicant_approval_stage
   SET description = CASE upper(name)
        WHEN 'SCREENING' THEN 'Initial eligibility and document completeness check'
        WHEN 'SHORTLISTING' THEN 'Shortlist candidates against job requirements'
        WHEN 'INTERVIEW' THEN 'Structured interview and competency assessment'
        WHEN 'REFERENCE CHECKS' THEN 'Verify referees, qualifications and employment history'
        WHEN 'FINAL APPROVAL' THEN 'Final approval and offer recommendation'
        ELSE coalesce(description, '')
       END
 WHERE description IS NULL OR description = '';

ALTER TABLE public.selection_scheme ADD COLUMN IF NOT EXISTS description character varying(500);
ALTER TABLE public.selection_scheme ADD COLUMN IF NOT EXISTS academic_weight integer DEFAULT 30;
ALTER TABLE public.selection_scheme ADD COLUMN IF NOT EXISTS experience_weight integer DEFAULT 20;
ALTER TABLE public.selection_scheme ADD COLUMN IF NOT EXISTS interview_weight integer DEFAULT 50;
ALTER TABLE public.selection_scheme ADD COLUMN IF NOT EXISTS minimum_score integer DEFAULT 50;
ALTER TABLE public.selection_scheme ADD COLUMN IF NOT EXISTS status character varying(20) DEFAULT 'ACTIVE';

UPDATE public.selection_scheme SET academic_weight = 30 WHERE academic_weight IS NULL;
UPDATE public.selection_scheme SET experience_weight = 20 WHERE experience_weight IS NULL;
UPDATE public.selection_scheme SET interview_weight = 50 WHERE interview_weight IS NULL;
UPDATE public.selection_scheme SET minimum_score = 50 WHERE minimum_score IS NULL;
UPDATE public.selection_scheme SET status = 'ACTIVE' WHERE status IS NULL;
UPDATE public.selection_scheme SET version = 0 WHERE version IS NULL;
UPDATE public.recruitment_applicant_approval_stage SET version = 0 WHERE version IS NULL;

INSERT INTO public.selection_scheme
    (name, description, academic_weight, experience_weight, interview_weight,
     minimum_score, status, active, deleted, version, created_date, last_modified_date)
SELECT v.name, v.description, v.academic_weight, v.experience_weight, v.interview_weight,
       v.minimum_score, 'ACTIVE', true, false, 0, now(), now()
FROM (VALUES
    ('Academic Merit Scheme',
     'Weighted towards academic qualifications for lecturer and research roles',
     50, 20, 30, 60),
    ('Professional Experience Scheme',
     'Emphasises prior work experience for administrative and technical roles',
     20, 50, 30, 55),
    ('Balanced Competency Scheme',
     'Balanced assessment across academics, experience and interview performance',
     30, 20, 50, 50),
    ('Finance & Procurement Scheme',
     'Weights professional experience and interview for finance and procurement roles',
     25, 35, 40, 55)
) AS v(name, description, academic_weight, experience_weight, interview_weight, minimum_score)
WHERE NOT EXISTS (
    SELECT 1 FROM public.selection_scheme s WHERE lower(s.name) = lower(v.name)
);
