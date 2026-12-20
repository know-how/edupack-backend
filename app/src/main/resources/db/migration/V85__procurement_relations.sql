-- ============================================================================
-- V85: Procurement relationship hardening.
-- Adds validated foreign keys and join indexes for requisitions, orders,
-- comparative schedules and budget tracking references.
-- ============================================================================
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_proc_requisition_department') THEN
        ALTER TABLE public.procurement_requisition_header ADD CONSTRAINT fk_proc_requisition_department
            FOREIGN KEY (department_id) REFERENCES public.human_resource_department(id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_proc_order_department') THEN
        ALTER TABLE public.procurement_order_header ADD CONSTRAINT fk_proc_order_department
            FOREIGN KEY (department_id) REFERENCES public.human_resource_department(id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_proc_order_vote_line') THEN
        ALTER TABLE public.procurement_order_header ADD CONSTRAINT fk_proc_order_vote_line
            FOREIGN KEY (vote_code) REFERENCES public.finance_vote_line(vote_code) ON UPDATE CASCADE ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_proc_order_line_requisition') THEN
        ALTER TABLE public.procurement_order_line ADD CONSTRAINT fk_proc_order_line_requisition
            FOREIGN KEY (requisition_line_id) REFERENCES public.procurement_requisition_line(id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_proc_comparative_requisition') THEN
        ALTER TABLE public.procurement_comparative_schedule ADD CONSTRAINT fk_proc_comparative_requisition
            FOREIGN KEY (requisition_line_id) REFERENCES public.procurement_requisition_line(id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_proc_budget_allocation_department') THEN
        ALTER TABLE public.procurement_budget_allocation ADD CONSTRAINT fk_proc_budget_allocation_department
            FOREIGN KEY (department_id) REFERENCES public.human_resource_department(id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_proc_budget_allocation_line') THEN
        ALTER TABLE public.procurement_budget_allocation ADD CONSTRAINT fk_proc_budget_allocation_line
            FOREIGN KEY (requisition_line_id) REFERENCES public.procurement_requisition_line(id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_proc_budget_balance_department') THEN
        ALTER TABLE public.procurement_budget_balance ADD CONSTRAINT fk_proc_budget_balance_department
            FOREIGN KEY (department_id) REFERENCES public.human_resource_department(id) ON DELETE SET NULL;
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS idx_proc_requisition_department ON public.procurement_requisition_header(department_id);
CREATE INDEX IF NOT EXISTS idx_proc_requisition_budget ON public.procurement_requisition_header(budget_id);
CREATE INDEX IF NOT EXISTS idx_proc_order_department ON public.procurement_order_header(department_id);
CREATE INDEX IF NOT EXISTS idx_proc_order_vote_code ON public.procurement_order_header(vote_code);
CREATE INDEX IF NOT EXISTS idx_proc_order_line_requisition ON public.procurement_order_line(requisition_line_id);
CREATE INDEX IF NOT EXISTS idx_proc_comparative_requisition ON public.procurement_comparative_schedule(requisition_line_id);
CREATE INDEX IF NOT EXISTS idx_proc_budget_alloc_department ON public.procurement_budget_allocation(department_id);
CREATE INDEX IF NOT EXISTS idx_proc_budget_alloc_line ON public.procurement_budget_allocation(requisition_line_id);
CREATE INDEX IF NOT EXISTS idx_proc_budget_balance_department ON public.procurement_budget_balance(department_id);
