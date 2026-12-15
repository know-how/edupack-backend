-- ============================================================================
-- Edupack ERP - V52: Procurement requisition approval stages + shared UoM
-- ============================================================================
-- Stage-based approval for requisitions using the shared Stages /
-- ApprovalStageHistory mapped superclasses and the Approver base.
-- Also links requisition lines to the Parameters unit_of_measurement master.

CREATE TABLE IF NOT EXISTS public.procurement_requisition_stage (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    name                character varying(255),
    priority            integer NOT NULL
);

CREATE INDEX IF NOT EXISTS ix_proc_requisition_stage_priority
    ON public.procurement_requisition_stage (priority);

CREATE TABLE IF NOT EXISTS public.procurement_requisition_stage_approver (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    stage_id            bigint NOT NULL,
    approver_id         bigint,
    CONSTRAINT fk_proc_requisition_approver_stage FOREIGN KEY (stage_id)
        REFERENCES public.procurement_requisition_stage (id) ON DELETE CASCADE,
    CONSTRAINT fk_proc_requisition_approver_employee FOREIGN KEY (approver_id)
        REFERENCES public.human_resource_employee (id) ON DELETE SET NULL
);

CREATE INDEX IF NOT EXISTS ix_proc_requisition_approver_stage
    ON public.procurement_requisition_stage_approver (stage_id);

ALTER TABLE public.procurement_requisition_header
    ADD COLUMN IF NOT EXISTS stage_id bigint;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'fk_proc_requisition_header_stage'
    ) THEN
        ALTER TABLE public.procurement_requisition_header
            ADD CONSTRAINT fk_proc_requisition_header_stage
            FOREIGN KEY (stage_id) REFERENCES public.procurement_requisition_stage (id)
            ON DELETE SET NULL;
    END IF;
END $$;

ALTER TABLE public.procurement_requisition_line
    ADD COLUMN IF NOT EXISTS unit_of_measurement_id bigint;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'fk_proc_requisition_line_uom'
    ) THEN
        ALTER TABLE public.procurement_requisition_line
            ADD CONSTRAINT fk_proc_requisition_line_uom
            FOREIGN KEY (unit_of_measurement_id) REFERENCES public.unit_of_measurement (id)
            ON DELETE SET NULL;
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS ix_proc_requisition_line_uom
    ON public.procurement_requisition_line (unit_of_measurement_id);

-- Rework history to ApprovalStageHistory (requisition-level and optional line-level entries)
ALTER TABLE public.procurement_requisition_history
    ALTER COLUMN line_id DROP NOT NULL;

ALTER TABLE public.procurement_requisition_history
    ALTER COLUMN outcome TYPE character varying(255);

ALTER TABLE public.procurement_requisition_history
    ADD COLUMN IF NOT EXISTS requisition_id bigint;

ALTER TABLE public.procurement_requisition_history
    ADD COLUMN IF NOT EXISTS stage_id bigint;

ALTER TABLE public.procurement_requisition_history
    ADD COLUMN IF NOT EXISTS action_date date;

ALTER TABLE public.procurement_requisition_history
    ADD COLUMN IF NOT EXISTS comment character varying(500);

UPDATE public.procurement_requisition_history
   SET comment = comments
 WHERE comment IS NULL;

UPDATE public.procurement_requisition_history h
   SET requisition_id = l.header_id
  FROM public.procurement_requisition_line l
 WHERE h.line_id = l.id
   AND h.requisition_id IS NULL;

DELETE FROM public.procurement_requisition_history
 WHERE requisition_id IS NULL;

ALTER TABLE public.procurement_requisition_history
    DROP COLUMN IF EXISTS comments;

ALTER TABLE public.procurement_requisition_history
    DROP COLUMN IF EXISTS stage;

ALTER TABLE public.procurement_requisition_history
    ALTER COLUMN requisition_id SET NOT NULL;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'fk_proc_requisition_history_requisition'
    ) THEN
        ALTER TABLE public.procurement_requisition_history
            ADD CONSTRAINT fk_proc_requisition_history_requisition
            FOREIGN KEY (requisition_id) REFERENCES public.procurement_requisition_header (id)
            ON DELETE CASCADE;
    END IF;
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'fk_proc_requisition_history_stage'
    ) THEN
        ALTER TABLE public.procurement_requisition_history
            ADD CONSTRAINT fk_proc_requisition_history_stage
            FOREIGN KEY (stage_id) REFERENCES public.procurement_requisition_stage (id)
            ON DELETE SET NULL;
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS ix_proc_requisition_history_req
    ON public.procurement_requisition_history (requisition_id);
