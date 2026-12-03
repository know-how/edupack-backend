-- ============================================================================
-- Edupack ERP - V9: Billing Operational Indexes
-- ============================================================================
-- The V3 migration created the billing tables (student_account, billing_run,
-- invoice, invoice_line, credit_note, debit_note, payment_allocation) with
-- their primary FKs. This migration adds the operational query-path indexes
-- the Billing vertical slice needs:
--
--   * per-student invoice lists and status filtering
--   * overdue / outstanding invoice queries (partial index)
--   * per-invoice line lookups by fee item
--   * credit/debit note lists by status and date
--   * payment allocation lists by date
--   * billing run lists by date
--
-- All statements are additive; no schema/type changes (Hibernate validate-safe).
-- ============================================================================

-- Per-student invoice list + status filter (billing screen)
CREATE INDEX IF NOT EXISTS idx_invoice_student_status
    ON invoice (student_account_id, status);

-- Overdue / outstanding invoices: ISSUED and PARTIALLY_PAID invoices ordered
-- by due date (aging + dunning queries). Partial index keeps the index small.
CREATE INDEX IF NOT EXISTS idx_invoice_outstanding
    ON invoice (due_date)
    WHERE status IN ('ISSUED', 'PARTIALLY_PAID') AND deleted = false;

-- Invoice lines by fee item (fee-structure drill-down)
CREATE INDEX IF NOT EXISTS idx_invoice_line_fee_item
    ON invoice_line (fee_item_id);

-- Credit / debit notes by status and date
CREATE INDEX IF NOT EXISTS idx_credit_note_status ON credit_note (status);
CREATE INDEX IF NOT EXISTS idx_credit_note_date   ON credit_note (note_date);
CREATE INDEX IF NOT EXISTS idx_debit_note_status  ON debit_note (status);
CREATE INDEX IF NOT EXISTS idx_debit_note_date    ON debit_note (note_date);

-- Payment allocations by payment date (cashbook / receipt lookups)
CREATE INDEX IF NOT EXISTS idx_payment_allocation_date ON payment_allocation (payment_date);

-- Billing runs by run date (run history)
CREATE INDEX IF NOT EXISTS idx_billing_run_date ON billing_run (run_date);
