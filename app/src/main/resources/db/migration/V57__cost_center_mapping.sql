-- ============================================================================
-- Edupack ERP - V57: Cost centre -> department mapping + vote line fiscal year
-- ============================================================================
-- Cost centres belong to a department (and optionally a sub-department) and
-- identify the ERP module they serve. Vote lines (budget lines) carry a
-- required cost centre and fiscal year.

ALTER TABLE public.cost_center
    ADD COLUMN IF NOT EXISTS department_id bigint;
ALTER TABLE public.cost_center
    ADD COLUMN IF NOT EXISTS sub_department_id bigint;
ALTER TABLE public.cost_center
    ADD COLUMN IF NOT EXISTS module_route character varying(255);

ALTER TABLE public.finance_vote_line
    ADD COLUMN IF NOT EXISTS fiscal_year_id bigint;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_cost_center_department') THEN
        ALTER TABLE public.cost_center ADD CONSTRAINT fk_cost_center_department
            FOREIGN KEY (department_id) REFERENCES public.human_resource_department (id)
            ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_cost_center_sub_department') THEN
        ALTER TABLE public.cost_center ADD CONSTRAINT fk_cost_center_sub_department
            FOREIGN KEY (sub_department_id) REFERENCES public.human_resource_sub_department (id)
            ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_fin_vote_line_fiscal_year') THEN
        ALTER TABLE public.finance_vote_line ADD CONSTRAINT fk_fin_vote_line_fiscal_year
            FOREIGN KEY (fiscal_year_id) REFERENCES public.fiscal_year (id)
            ON DELETE SET NULL;
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS ix_cost_center_department
    ON public.cost_center (department_id);
CREATE INDEX IF NOT EXISTS ix_cost_center_sub_department
    ON public.cost_center (sub_department_id);
CREATE INDEX IF NOT EXISTS ix_fin_vote_line_fiscal_year
    ON public.finance_vote_line (fiscal_year_id);
