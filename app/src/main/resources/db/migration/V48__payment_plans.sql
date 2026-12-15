-- ============================================================================
-- Edupack ERP - V48: Payment plans
-- ============================================================================
-- Instalment plans against customer/student debt: schedule, payments,
-- reversals, notices, tariffs, configuration and action log.

CREATE TABLE IF NOT EXISTS public.payment_plan (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    plan_number varchar(64) NOT NULL, account_number varchar(64) NOT NULL,
    customer_name varchar(255), tariff_code varchar(64), debt numeric(19,2),
    repayment_period integer, start_date date, end_date date,
    deposit numeric(19,2), credit numeric(19,2), plan_status varchar(32)
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_payment_plan_number ON public.payment_plan (plan_number);
CREATE INDEX IF NOT EXISTS ix_payment_plan_account ON public.payment_plan (account_number);
CREATE INDEX IF NOT EXISTS ix_payment_plan_status ON public.payment_plan (plan_status);

CREATE TABLE IF NOT EXISTS public.payment_plan_installment (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    plan_id bigint NOT NULL, installment_number integer NOT NULL, due_date date,
    amount_due numeric(19,2), amount_paid numeric(19,2), status varchar(32),
    CONSTRAINT fk_pp_installment_plan FOREIGN KEY (plan_id)
        REFERENCES public.payment_plan (id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS ix_pp_installment_plan ON public.payment_plan_installment (plan_id);

CREATE TABLE IF NOT EXISTS public.payment_plan_payment (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    plan_id bigint NOT NULL, account_number varchar(64), date_paid date,
    amount numeric(19,2), purpose varchar(64), receipt_number varchar(64) NOT NULL, status varchar(32),
    CONSTRAINT fk_pp_payment_plan FOREIGN KEY (plan_id)
        REFERENCES public.payment_plan (id) ON DELETE CASCADE
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_pp_payment_receipt ON public.payment_plan_payment (receipt_number);
CREATE INDEX IF NOT EXISTS ix_pp_payment_plan ON public.payment_plan_payment (plan_id);

CREATE TABLE IF NOT EXISTS public.payment_plan_reversal (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    plan_id bigint NOT NULL, account_number varchar(64), date_paid date,
    amount numeric(19,2), receipt_number varchar(64) NOT NULL, purpose varchar(255),
    approved_by varchar(120),
    CONSTRAINT fk_pp_reversal_plan FOREIGN KEY (plan_id)
        REFERENCES public.payment_plan (id) ON DELETE CASCADE
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_pp_reversal_receipt ON public.payment_plan_reversal (receipt_number);

CREATE TABLE IF NOT EXISTS public.payment_plan_notice (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    plan_id bigint NOT NULL, notice_number integer NOT NULL, notice_initiator varchar(120),
    start_date date, end_date date,
    CONSTRAINT fk_pp_notice_plan FOREIGN KEY (plan_id)
        REFERENCES public.payment_plan (id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS ix_pp_notice_plan ON public.payment_plan_notice (plan_id);

CREATE TABLE IF NOT EXISTS public.payment_plan_tariff (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    tariff_code varchar(64) NOT NULL, tariff_name varchar(120) NOT NULL,
    min_amount numeric(19,2), max_period integer
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_pp_tariff_code ON public.payment_plan_tariff (tariff_code);

CREATE TABLE IF NOT EXISTS public.payment_plan_config (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    number_of_plans integer, first_notice_days integer, second_notice_days integer, summon_days integer
);

CREATE TABLE IF NOT EXISTS public.payment_plan_action (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    plan_id bigint, action_date date, action varchar(64), notes varchar(500), actioned_by varchar(120),
    CONSTRAINT fk_pp_action_plan FOREIGN KEY (plan_id)
        REFERENCES public.payment_plan (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS public.payment_plan_message_template (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    template varchar(2000)
);
