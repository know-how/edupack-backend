-- ============================================================================
-- Edupack ERP - V50: Procurement RFQ approval stages
-- ============================================================================
-- Stage-based approval for RFQs, using the shared Stages /
-- ApprovalStageHistory mapped superclasses and the Approver base.

CREATE TABLE IF NOT EXISTS public.procurement_rfq_stage (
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

CREATE INDEX IF NOT EXISTS ix_proc_rfq_stage_priority
    ON public.procurement_rfq_stage (priority);

CREATE TABLE IF NOT EXISTS public.procurement_rfq_stage_approver (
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
    CONSTRAINT fk_proc_rfq_approver_stage FOREIGN KEY (stage_id)
        REFERENCES public.procurement_rfq_stage (id) ON DELETE CASCADE,
    CONSTRAINT fk_proc_rfq_approver_employee FOREIGN KEY (approver_id)
        REFERENCES public.human_resource_employee (id) ON DELETE SET NULL
);

CREATE INDEX IF NOT EXISTS ix_proc_rfq_approver_stage
    ON public.procurement_rfq_stage_approver (stage_id);

CREATE TABLE IF NOT EXISTS public.procurement_rfq_history (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    rfq_id              bigint NOT NULL,
    stage_id            bigint,
    approver            character varying(120),
    action_date         date,
    outcome             character varying(255),
    comment             character varying(500),
    CONSTRAINT fk_proc_rfq_history_rfq FOREIGN KEY (rfq_id)
        REFERENCES public.procurement_rfq_header (id) ON DELETE CASCADE,
    CONSTRAINT fk_proc_rfq_history_stage FOREIGN KEY (stage_id)
        REFERENCES public.procurement_rfq_stage (id) ON DELETE SET NULL
);

CREATE INDEX IF NOT EXISTS ix_proc_rfq_history_rfq
    ON public.procurement_rfq_history (rfq_id);

ALTER TABLE public.procurement_rfq_header
    ADD COLUMN IF NOT EXISTS stage_id bigint;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'fk_proc_rfq_header_stage'
    ) THEN
        ALTER TABLE public.procurement_rfq_header
            ADD CONSTRAINT fk_proc_rfq_header_stage
            FOREIGN KEY (stage_id) REFERENCES public.procurement_rfq_stage (id)
            ON DELETE SET NULL;
    END IF;
END $$;
