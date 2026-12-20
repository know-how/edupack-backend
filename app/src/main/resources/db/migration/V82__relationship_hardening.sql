-- ============================================================================
-- V82: Phase 2 relationship hardening — fee-structure item uniqueness and
-- supporting indexes for the receipt/billing/financial relation mappings.
-- Foreign key constraints already exist on these columns from earlier
-- migrations; this migration adds the missing unique index and join indexes.
-- ============================================================================
CREATE UNIQUE INDEX IF NOT EXISTS uk_fee_structure_item_pair
    ON public.fee_structure_item(fee_structure_id, fee_item_id)
    WHERE deleted = false;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_invoice_line_fee_item') THEN
        ALTER TABLE public.invoice_line
            ADD CONSTRAINT fk_invoice_line_fee_item FOREIGN KEY (fee_item_id)
                REFERENCES public.fee_item(id);
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS idx_invoice_line_fee_item ON public.invoice_line(fee_item_id);
CREATE INDEX IF NOT EXISTS idx_receipt_student_account ON public.receipt(student_account_id);
CREATE INDEX IF NOT EXISTS idx_receipt_journal ON public.receipt(journal_entry_id);
CREATE INDEX IF NOT EXISTS idx_payment_allocation_receipt ON public.payment_allocation(receipt_id);
CREATE INDEX IF NOT EXISTS idx_payment_allocation_journal ON public.payment_allocation(journal_entry_id);
CREATE INDEX IF NOT EXISTS idx_credit_note_journal ON public.credit_note(journal_entry_id);
CREATE INDEX IF NOT EXISTS idx_debit_note_journal ON public.debit_note(journal_entry_id);
CREATE INDEX IF NOT EXISTS idx_student_account_student ON public.student_account(student_id);
CREATE INDEX IF NOT EXISTS idx_student_account_campus ON public.student_account(campus_id);
CREATE INDEX IF NOT EXISTS idx_billing_run_academic_year ON public.billing_run(academic_year_id);
CREATE INDEX IF NOT EXISTS idx_billing_run_program ON public.billing_run(program_id);
CREATE INDEX IF NOT EXISTS idx_journal_entry_period ON public.journal_entry(fiscal_period_id);
CREATE INDEX IF NOT EXISTS idx_finance_vote_line_cost_center ON public.finance_vote_line(cost_center_id);
CREATE INDEX IF NOT EXISTS idx_finance_vote_line_fiscal_year ON public.finance_vote_line(fiscal_year_id);
CREATE INDEX IF NOT EXISTS idx_finance_budget_cost_center ON public.finance_budget(cost_center_id);
CREATE INDEX IF NOT EXISTS idx_finance_budget_allocation_budget ON public.finance_budget_allocation(budget_id);
