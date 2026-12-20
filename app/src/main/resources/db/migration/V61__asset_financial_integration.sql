-- ============================================================================
-- Edupack ERP - V61: Asset management <-> financial accounting integration
-- ============================================================================
-- Aligns the physical asset register with the general ledger (ISO/TS 55010):
--   * campuses link to a legal entity (intra- vs inter-entity transfers)
--   * asset locations belong to a campus from the organisation structure
--   * assets carry financial book values (cost, accumulated depreciation,
--     impairment, residual value, useful life) and accounting dimensions
--   * posting profiles determine the ledger accounts per lifecycle event
--   * every lifecycle event is recorded in asset_book_transaction linked to
--     its posted journal entry
--   * cross-campus asset transfers with approval, depreciation cut-off and
--     intercompany accounting entries
--   * impairment and disposal gain/loss accounting

-- ---------------------------------------------------------------------------
-- 1. Organisation structure: campus -> legal entity
-- ---------------------------------------------------------------------------
ALTER TABLE public.campus
    ADD COLUMN IF NOT EXISTS legal_entity_id bigint;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_campus_legal_entity') THEN
        ALTER TABLE public.campus ADD CONSTRAINT fk_campus_legal_entity
            FOREIGN KEY (legal_entity_id) REFERENCES public.legal_entity (id) ON DELETE SET NULL;
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS ix_campus_legal_entity ON public.campus (legal_entity_id);

-- ---------------------------------------------------------------------------
-- 2. Asset locations belong to a campus
-- ---------------------------------------------------------------------------
ALTER TABLE public.asset_location
    ADD COLUMN IF NOT EXISTS campus_id bigint;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_asset_location_campus') THEN
        ALTER TABLE public.asset_location ADD CONSTRAINT fk_asset_location_campus
            FOREIGN KEY (campus_id) REFERENCES public.campus (id) ON DELETE SET NULL;
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS ix_asset_location_campus ON public.asset_location (campus_id);

-- ---------------------------------------------------------------------------
-- 3. Asset financial book fields and accounting dimensions
-- ---------------------------------------------------------------------------
ALTER TABLE public.asset ADD COLUMN IF NOT EXISTS campus_id bigint;
ALTER TABLE public.asset ADD COLUMN IF NOT EXISTS cost_center_id bigint;
ALTER TABLE public.asset ADD COLUMN IF NOT EXISTS department_id bigint;
ALTER TABLE public.asset ADD COLUMN IF NOT EXISTS fund_source varchar(32);
ALTER TABLE public.asset ADD COLUMN IF NOT EXISTS custodian varchar(255);
ALTER TABLE public.asset ADD COLUMN IF NOT EXISTS acquisition_cost numeric(19,4) DEFAULT 0;
ALTER TABLE public.asset ADD COLUMN IF NOT EXISTS accumulated_depreciation numeric(19,4) DEFAULT 0;
ALTER TABLE public.asset ADD COLUMN IF NOT EXISTS impairment_amount numeric(19,4) DEFAULT 0;
ALTER TABLE public.asset ADD COLUMN IF NOT EXISTS residual_value numeric(19,4) DEFAULT 0;
ALTER TABLE public.asset ADD COLUMN IF NOT EXISTS useful_life_months integer DEFAULT 60;
ALTER TABLE public.asset ADD COLUMN IF NOT EXISTS depreciation_method varchar(32) DEFAULT 'STRAIGHT_LINE';
ALTER TABLE public.asset ADD COLUMN IF NOT EXISTS depreciation_start_date date;
ALTER TABLE public.asset ADD COLUMN IF NOT EXISTS last_depreciation_date date;
ALTER TABLE public.asset ADD COLUMN IF NOT EXISTS in_service_date date;
ALTER TABLE public.asset ADD COLUMN IF NOT EXISTS disposal_date date;
ALTER TABLE public.asset ADD COLUMN IF NOT EXISTS capitalized boolean DEFAULT false;
ALTER TABLE public.asset ADD COLUMN IF NOT EXISTS budget_id bigint;
ALTER TABLE public.asset ADD COLUMN IF NOT EXISTS acquisition_journal_entry_id bigint;
ALTER TABLE public.asset ADD COLUMN IF NOT EXISTS disposal_journal_entry_id bigint;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_asset_campus') THEN
        ALTER TABLE public.asset ADD CONSTRAINT fk_asset_campus
            FOREIGN KEY (campus_id) REFERENCES public.campus (id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_asset_cost_center') THEN
        ALTER TABLE public.asset ADD CONSTRAINT fk_asset_cost_center
            FOREIGN KEY (cost_center_id) REFERENCES public.cost_center (id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_asset_department') THEN
        ALTER TABLE public.asset ADD CONSTRAINT fk_asset_department
            FOREIGN KEY (department_id) REFERENCES public.human_resource_department (id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_asset_budget') THEN
        ALTER TABLE public.asset ADD CONSTRAINT fk_asset_budget
            FOREIGN KEY (budget_id) REFERENCES public.finance_budget (id) ON DELETE SET NULL;
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS ix_asset_campus ON public.asset (campus_id);
CREATE INDEX IF NOT EXISTS ix_asset_cost_center ON public.asset (cost_center_id);
CREATE INDEX IF NOT EXISTS ix_asset_budget ON public.asset (budget_id);

-- Normalise book values for assets registered before financial integration.
UPDATE public.asset
   SET acquisition_cost = coalesce(value, 0)
 WHERE acquisition_cost IS NULL;
UPDATE public.asset
   SET accumulated_depreciation = 0
 WHERE accumulated_depreciation IS NULL;
UPDATE public.asset
   SET impairment_amount = 0
 WHERE impairment_amount IS NULL;
UPDATE public.asset
   SET residual_value = 0
 WHERE residual_value IS NULL;
UPDATE public.asset
   SET useful_life_months = 60
 WHERE useful_life_months IS NULL OR useful_life_months <= 0;
UPDATE public.asset
   SET depreciation_method = 'STRAIGHT_LINE'
 WHERE depreciation_method IS NULL;
UPDATE public.asset
   SET in_service_date = date_purchased
 WHERE in_service_date IS NULL AND date_purchased IS NOT NULL;
UPDATE public.asset
   SET depreciation_start_date = date_purchased
 WHERE depreciation_start_date IS NULL AND date_purchased IS NOT NULL;
UPDATE public.asset
   SET capitalized = (coalesce(value, 0) > 0)
 WHERE capitalized IS NULL OR capitalized = false;

-- ---------------------------------------------------------------------------
-- 4. Maintenance and disposal financial link fields
-- ---------------------------------------------------------------------------
ALTER TABLE public.asset_maintenance ADD COLUMN IF NOT EXISTS capitalized boolean DEFAULT false;
ALTER TABLE public.asset_maintenance ADD COLUMN IF NOT EXISTS journal_entry_id bigint;
ALTER TABLE public.asset_maintenance ADD COLUMN IF NOT EXISTS budget_id bigint;

ALTER TABLE public.asset_disposal ADD COLUMN IF NOT EXISTS sale_proceeds numeric(19,4) DEFAULT 0;
ALTER TABLE public.asset_disposal ADD COLUMN IF NOT EXISTS buyer varchar(255);
ALTER TABLE public.asset_disposal ADD COLUMN IF NOT EXISTS net_book_value numeric(19,4);
ALTER TABLE public.asset_disposal ADD COLUMN IF NOT EXISTS gain_loss numeric(19,4);
ALTER TABLE public.asset_disposal ADD COLUMN IF NOT EXISTS journal_entry_id bigint;

-- ---------------------------------------------------------------------------
-- 5. Posting profiles (account determination per classification or default)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.asset_posting_profile (
    id                                              BIGSERIAL PRIMARY KEY,
    active                                          boolean DEFAULT true,
    created_by                                      varchar(255),
    created_date                                    timestamp(6) without time zone,
    deleted                                         boolean DEFAULT false,
    last_modified_by                                varchar(255),
    last_modified_date                              timestamp(6) without time zone,
    version                                         integer,
    classification_id                               bigint,
    name                                            varchar(160) NOT NULL,
    asset_account_number                            varchar(20) NOT NULL DEFAULT '1500',
    accumulated_depreciation_account_number         varchar(20) NOT NULL DEFAULT '1600',
    depreciation_expense_account_number             varchar(20) NOT NULL DEFAULT '5200',
    maintenance_expense_account_number              varchar(20) NOT NULL DEFAULT '5700',
    impairment_loss_account_number                  varchar(20) NOT NULL DEFAULT '5910',
    accumulated_impairment_account_number           varchar(20) NOT NULL DEFAULT '1610',
    disposal_gain_account_number                    varchar(20) NOT NULL DEFAULT '4400',
    disposal_loss_account_number                    varchar(20) NOT NULL DEFAULT '5900',
    payable_account_number                          varchar(20) NOT NULL DEFAULT '2100',
    intercompany_receivable_account_number          varchar(20) NOT NULL DEFAULT '1800',
    intercompany_payable_account_number             varchar(20) NOT NULL DEFAULT '2600',
    CONSTRAINT fk_asset_posting_profile_classification FOREIGN KEY (classification_id)
        REFERENCES public.asset_classification (id) ON DELETE CASCADE
);

CREATE UNIQUE INDEX IF NOT EXISTS uk_asset_posting_profile_classification
    ON public.asset_posting_profile (classification_id)
    WHERE classification_id IS NOT NULL AND deleted = false;

-- ---------------------------------------------------------------------------
-- 6. Asset book transactions (physical event -> posted journal link)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.asset_book_transaction (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          varchar(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    varchar(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    asset_id            bigint NOT NULL,
    event_type          varchar(32) NOT NULL,
    event_date          date NOT NULL,
    amount              numeric(19,4) NOT NULL DEFAULT 0,
    fiscal_year_id      bigint,
    journal_entry_id    bigint,
    campus_id           bigint,
    cost_center_id      bigint,
    source_reference    varchar(120),
    description         varchar(500),
    CONSTRAINT fk_asset_book_txn_asset FOREIGN KEY (asset_id)
        REFERENCES public.asset (id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS ix_asset_book_txn_asset ON public.asset_book_transaction (asset_id);
CREATE INDEX IF NOT EXISTS ix_asset_book_txn_journal ON public.asset_book_transaction (journal_entry_id);
CREATE INDEX IF NOT EXISTS ix_asset_book_txn_event ON public.asset_book_transaction (event_type);

-- ---------------------------------------------------------------------------
-- 7. Cross-campus / inter-department transfer workflow
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.asset_transfer (
    id                              BIGSERIAL PRIMARY KEY,
    active                          boolean DEFAULT true,
    created_by                      varchar(255),
    created_date                    timestamp(6) without time zone,
    deleted                         boolean DEFAULT false,
    last_modified_by                varchar(255),
    last_modified_date              timestamp(6) without time zone,
    version                         integer,
    asset_id                        bigint NOT NULL,
    from_campus_id                  bigint,
    to_campus_id                    bigint,
    from_location_id                bigint,
    to_location_id                  bigint,
    from_cost_center_id             bigint,
    to_cost_center_id               bigint,
    from_department_id              bigint,
    to_department_id                bigint,
    from_fund_source                varchar(32),
    to_fund_source                  varchar(32),
    reason                          varchar(500),
    request_date                    date,
    requested_by                    varchar(160),
    approval_status                 varchar(24) NOT NULL DEFAULT 'PENDING',
    approved_by                     varchar(160),
    approval_date                   date,
    approval_reference              varchar(160),
    approval_document_path          varchar(1000),
    funding_clearance_reference     varchar(160),
    effective_date                  date,
    transfer_type                   varchar(24),
    depreciation_cutoff_date        date,
    depreciation_handling           varchar(48),
    current_period_depreciation     numeric(19,4) DEFAULT 0,
    journal_entry_id                bigint,
    completed_by                    varchar(160),
    completed_date                  date,
    rejection_reason                varchar(500),
    CONSTRAINT fk_asset_transfer_asset FOREIGN KEY (asset_id)
        REFERENCES public.asset (id) ON DELETE CASCADE,
    CONSTRAINT fk_asset_transfer_from_campus FOREIGN KEY (from_campus_id)
        REFERENCES public.campus (id) ON DELETE SET NULL,
    CONSTRAINT fk_asset_transfer_to_campus FOREIGN KEY (to_campus_id)
        REFERENCES public.campus (id) ON DELETE SET NULL,
    CONSTRAINT fk_asset_transfer_from_location FOREIGN KEY (from_location_id)
        REFERENCES public.asset_location (id) ON DELETE SET NULL,
    CONSTRAINT fk_asset_transfer_to_location FOREIGN KEY (to_location_id)
        REFERENCES public.asset_location (id) ON DELETE SET NULL,
    CONSTRAINT fk_asset_transfer_from_cc FOREIGN KEY (from_cost_center_id)
        REFERENCES public.cost_center (id) ON DELETE SET NULL,
    CONSTRAINT fk_asset_transfer_to_cc FOREIGN KEY (to_cost_center_id)
        REFERENCES public.cost_center (id) ON DELETE SET NULL,
    CONSTRAINT ck_asset_transfer_status CHECK (approval_status IN
        ('PENDING', 'APPROVED', 'REJECTED', 'COMPLETED', 'CANCELLED'))
);

CREATE INDEX IF NOT EXISTS ix_asset_transfer_asset ON public.asset_transfer (asset_id);
CREATE INDEX IF NOT EXISTS ix_asset_transfer_status ON public.asset_transfer (approval_status);

-- ---------------------------------------------------------------------------
-- 8. Asset impairment history
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.asset_impairment (
    id                      BIGSERIAL PRIMARY KEY,
    active                  boolean DEFAULT true,
    created_by              varchar(255),
    created_date            timestamp(6) without time zone,
    deleted                 boolean DEFAULT false,
    last_modified_by        varchar(255),
    last_modified_date      timestamp(6) without time zone,
    version                 integer,
    asset_id                bigint NOT NULL,
    impairment_date         date NOT NULL,
    amount                  numeric(19,4) NOT NULL,
    reason                  varchar(500),
    carrying_before         numeric(19,4),
    carrying_after          numeric(19,4),
    campus_id               bigint,
    cost_center_id          bigint,
    journal_entry_id        bigint,
    CONSTRAINT fk_asset_impairment_asset FOREIGN KEY (asset_id)
        REFERENCES public.asset (id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS ix_asset_impairment_asset ON public.asset_impairment (asset_id);

-- ---------------------------------------------------------------------------
-- 9. Seed asset accounting accounts (chart of accounts + open fiscal years)
-- ---------------------------------------------------------------------------
INSERT INTO public.chart_of_accounts
    (account_number, account_name, account_type, normal_balance, description,
     is_postable, is_control, active, deleted)
SELECT v.account_number, v.account_name, v.account_type, v.normal_balance, v.description,
       true, false, true, false
FROM (VALUES
    ('1610', 'Accumulated Impairment', 'ASSET', 'CREDIT', 'Accumulated impairment losses on fixed assets'),
    ('1800', 'Intercompany Receivable', 'ASSET', 'DEBIT', 'Amounts due from other legal entities within the institution'),
    ('2600', 'Intercompany Payable', 'LIABILITY', 'CREDIT', 'Amounts due to other legal entities within the institution'),
    ('5900', 'Loss on Disposal of Assets', 'EXPENSE', 'DEBIT', 'Loss recognised on disposal or scrapping of fixed assets'),
    ('5910', 'Impairment Loss', 'EXPENSE', 'DEBIT', 'Impairment write-down of fixed assets')
) AS v(account_number, account_name, account_type, normal_balance, description)
WHERE NOT EXISTS (
    SELECT 1 FROM public.chart_of_accounts c WHERE c.account_number = v.account_number
);

UPDATE public.chart_of_accounts c
   SET status = coalesce(c.status, 'ACTIVE')
 WHERE c.account_number IN ('1610', '1800', '2600', '5900', '5910');

UPDATE public.chart_of_accounts c
   SET financial_category_class_id = k.id
  FROM public.finance_category_class k
 WHERE c.financial_category_class_id IS NULL
   AND c.account_number IN ('1610', '1800', '2600', '5900', '5910')
   AND k.name = CASE c.account_type
        WHEN 'ASSET' THEN 'Assets'
        WHEN 'LIABILITY' THEN 'Liabilities'
        WHEN 'EQUITY' THEN 'Equity'
        WHEN 'REVENUE' THEN 'Revenue'
        WHEN 'EXPENSE' THEN 'Expenses'
        ELSE NULL END;

UPDATE public.chart_of_accounts c
   SET financial_category_sub_class_id = s.id
  FROM public.finance_category_sub_class s
 WHERE c.financial_category_sub_class_id IS NULL
   AND s.financial_category_class_id = c.financial_category_class_id
   AND c.account_number IN ('1610', '1800', '2600', '5900', '5910')
   AND s.name = CASE
        WHEN c.account_number = '1610' THEN 'Non-Current Assets'
        WHEN c.account_number = '1800' THEN 'Current Assets'
        WHEN c.account_number = '2600' THEN 'Current Liabilities'
        ELSE 'Operating Expenses' END;

UPDATE public.chart_of_accounts c
   SET financial_category_id = k.id
  FROM public.finance_account_category k
  JOIN public.finance_category_sub_class s ON s.id = k.financial_category_sub_class_id
 WHERE c.financial_category_id IS NULL
   AND c.account_number IN ('1610', '1800', '2600', '5900', '5910')
   AND s.financial_category_class_id = c.financial_category_class_id
   AND k.name = CASE
        WHEN c.account_number = '1610' THEN 'Fixed Assets'
        WHEN c.account_number = '1800' THEN 'Receivables'
        WHEN c.account_number = '2600' THEN 'Payables'
        ELSE 'Operating Expenses' END;

INSERT INTO public.ledger_account
    (account_number, account_name, account_type, normal_balance,
     opening_balance, current_balance, fiscal_year_id, parent_account_id, description)
SELECT c.account_number, c.account_name, c.account_type, c.normal_balance,
       0, 0, fy.id, c.id, c.description
FROM public.chart_of_accounts c
CROSS JOIN public.fiscal_year fy
WHERE fy.status = 'OPEN'
  AND c.account_number IN ('1610', '1800', '2600', '5900', '5910')
  AND NOT EXISTS (
      SELECT 1 FROM public.ledger_account la
      WHERE la.account_number = c.account_number AND la.fiscal_year_id = fy.id
  );

-- ---------------------------------------------------------------------------
-- 10. Default posting profile
-- ---------------------------------------------------------------------------
INSERT INTO public.asset_posting_profile
    (name, classification_id, active, deleted,
     asset_account_number, accumulated_depreciation_account_number, depreciation_expense_account_number,
     maintenance_expense_account_number, impairment_loss_account_number, accumulated_impairment_account_number,
     disposal_gain_account_number, disposal_loss_account_number, payable_account_number,
     intercompany_receivable_account_number, intercompany_payable_account_number)
SELECT 'Default asset posting profile', NULL, true, false,
       '1500', '1600', '5200', '5700', '5910', '1610', '4400', '5900', '2100', '1800', '2600'
WHERE NOT EXISTS (
    SELECT 1 FROM public.asset_posting_profile
    WHERE classification_id IS NULL AND coalesce(deleted, false) = false
);
