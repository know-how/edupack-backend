-- ============================================================================
-- Edupack ERP - V54: Vote lines and vote ledger (Financial module)
-- ============================================================================
-- Ported from lads ProgramBasedBudgeting votes + App\VoteLedger so that vote
-- codes are created in the financial module and picked by Voucher and
-- Procurement. Balances are derived from budget_amount + ledger credits/debits.

CREATE TABLE IF NOT EXISTS public.finance_vote_line (
    id                          BIGSERIAL PRIMARY KEY,
    active                      boolean DEFAULT true,
    created_by                  character varying(255),
    created_date                timestamp(6) without time zone,
    deleted                     boolean DEFAULT false,
    last_modified_by            character varying(255),
    last_modified_date          timestamp(6) without time zone,
    version                     integer,
    vote_code                   character varying(64) NOT NULL,
    description                 character varying(500) NOT NULL,
    cost_center_id              bigint,
    account_number              character varying(20),
    chart_vote_code             character varying(64),
    programme                   character varying(120),
    sub_programme               character varying(120),
    category                    character varying(120),
    sub_category                character varying(120),
    voucher_promun_vote_code    character varying(64),
    budget_amount               numeric(19,4) NOT NULL DEFAULT 0,
    status                      character varying(32) DEFAULT 'ACTIVE',
    notes                       character varying(500),
    CONSTRAINT uk_fin_vote_line_code UNIQUE (vote_code),
    CONSTRAINT fk_fin_vote_line_cost_center FOREIGN KEY (cost_center_id)
        REFERENCES public.cost_center (id) ON DELETE SET NULL,
    CONSTRAINT fk_fin_vote_line_account FOREIGN KEY (account_number)
        REFERENCES public.chart_of_accounts (account_number) ON DELETE SET NULL
);

CREATE INDEX IF NOT EXISTS ix_fin_vote_line_cost_center
    ON public.finance_vote_line (cost_center_id);
CREATE INDEX IF NOT EXISTS ix_fin_vote_line_account
    ON public.finance_vote_line (account_number);

CREATE TABLE IF NOT EXISTS public.finance_vote_ledger (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    vote_line_id        bigint NOT NULL,
    credit              numeric(19,4) NOT NULL DEFAULT 0,
    debit               numeric(19,4) NOT NULL DEFAULT 0,
    source              character varying(64),
    external_doc        character varying(120),
    status              character varying(32) NOT NULL DEFAULT 'PENDING',
    description         character varying(500),
    transaction_date    date,
    CONSTRAINT fk_fin_vote_ledger_line FOREIGN KEY (vote_line_id)
        REFERENCES public.finance_vote_line (id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS ix_fin_vote_ledger_line
    ON public.finance_vote_ledger (vote_line_id);
CREATE INDEX IF NOT EXISTS ix_fin_vote_ledger_doc
    ON public.finance_vote_ledger (source, external_doc);
