-- ============================================================================
-- Edupack ERP - V37: Hierarchical budget allocations
-- ============================================================================
-- A departmental budget can be shared across sub-departments and sections.
-- Budget lines remain at department level; allocations describe the split.

CREATE TABLE IF NOT EXISTS public.finance_budget_allocation (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    budget_id           bigint NOT NULL,
    unit_type           character varying(20) NOT NULL,
    unit_id             bigint,
    unit_name           character varying(255),
    unit_code           character varying(64),
    parent_unit_id      bigint,
    parent_unit_name    character varying(255),
    amount              numeric(19,4) NOT NULL DEFAULT 0,
    allocation_percent  numeric(9,4),
    notes               character varying(500),
    CONSTRAINT fk_budget_allocation_budget
        FOREIGN KEY (budget_id) REFERENCES public.finance_budget (id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_budget_allocation_budget
    ON public.finance_budget_allocation (budget_id);
