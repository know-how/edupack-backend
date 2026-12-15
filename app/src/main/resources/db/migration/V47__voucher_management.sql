-- ============================================================================
-- Edupack ERP - V47: Voucher management
-- ============================================================================
-- Stage-based voucher approval, payments, bank changes, virements,
-- classifications, votes and history.

CREATE TABLE IF NOT EXISTS public.voucher_stage (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    name varchar(120) NOT NULL, priority integer, allocation varchar(16)
);

CREATE TABLE IF NOT EXISTS public.voucher_stage_approver (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    stage_id bigint NOT NULL, employee_id bigint, employee_id2 bigint,
    CONSTRAINT fk_voucher_approver_stage FOREIGN KEY (stage_id)
        REFERENCES public.voucher_stage (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS public.voucher_classification (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    title varchar(120) NOT NULL, status varchar(32)
);

CREATE TABLE IF NOT EXISTS public.voucher_promun_vote (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    vote_code varchar(64) NOT NULL, description varchar(255), cost_centre varchar(64), status varchar(32)
);

CREATE TABLE IF NOT EXISTS public.voucher (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    department_id bigint, date_requested date, description varchar(500), initiator varchar(120),
    category varchar(64), stage_id bigint, type varchar(32), status varchar(32),
    beneficiary varchar(255), beneficiary_account varchar(64), vote_code varchar(64),
    budget_query varchar(8), source_account varchar(64), has_tax varchar(8),
    voucher_amount numeric(19,4), order_no bigint, contract_no varchar(64), invoice_no varchar(64),
    delivery_date date, voucher_number varchar(64), demoted varchar(8), reversed varchar(8),
    classification_id bigint,
    CONSTRAINT fk_voucher_stage FOREIGN KEY (stage_id)
        REFERENCES public.voucher_stage (id) ON DELETE SET NULL,
    CONSTRAINT fk_voucher_classification FOREIGN KEY (classification_id)
        REFERENCES public.voucher_classification (id) ON DELETE SET NULL
);

CREATE INDEX IF NOT EXISTS ix_voucher_status ON public.voucher (status);

CREATE TABLE IF NOT EXISTS public.voucher_history (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    voucher_id bigint NOT NULL, approver varchar(120), stage_id bigint, action_date date,
    comment varchar(500), outcome varchar(32),
    CONSTRAINT fk_voucher_history_voucher FOREIGN KEY (voucher_id)
        REFERENCES public.voucher (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS public.voucher_attachment (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    voucher_id bigint NOT NULL, attachment_type varchar(64), path varchar(1000), notes varchar(500),
    CONSTRAINT fk_voucher_attachment_voucher FOREIGN KEY (voucher_id)
        REFERENCES public.voucher (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS public.voucher_payment (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    voucher_id bigint NOT NULL, amount numeric(19,4), payment_date date, source_account varchar(64),
    reference varchar(64), paid_by varchar(120),
    CONSTRAINT fk_voucher_payment_voucher FOREIGN KEY (voucher_id)
        REFERENCES public.voucher (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS public.voucher_bank_change (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    voucher_id bigint NOT NULL, old_account varchar(64), new_account varchar(64),
    requested_by varchar(120), status varchar(32), notes varchar(500), approved_by varchar(120),
    CONSTRAINT fk_voucher_bank_change_voucher FOREIGN KEY (voucher_id)
        REFERENCES public.voucher (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS public.voucher_virement (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    amount numeric(19,4), debit_vote_code varchar(64), credit_vote_code varchar(64),
    description varchar(500), status varchar(32), authorised_by varchar(120), posted_by varchar(120)
);
