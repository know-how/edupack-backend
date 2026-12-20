-- ============================================================================
-- V81: Billing linked to published Fee Structures, fee items, discounts and
-- waivers. Invoices retain the structure/version used; invoice lines retain
-- the fee structure item and fee item that generated them.
-- ============================================================================
ALTER TABLE public.invoice
    ADD COLUMN IF NOT EXISTS fee_structure_id bigint;
ALTER TABLE public.invoice
    ADD COLUMN IF NOT EXISTS fee_structure_version integer;
ALTER TABLE public.invoice_line
    ADD COLUMN IF NOT EXISTS fee_structure_item_id bigint;

CREATE INDEX IF NOT EXISTS idx_invoice_fee_structure ON public.invoice(fee_structure_id);
CREATE INDEX IF NOT EXISTS idx_invoice_line_structure_item ON public.invoice_line(fee_structure_item_id);

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_invoice_fee_structure') THEN
        ALTER TABLE public.invoice
            ADD CONSTRAINT fk_invoice_fee_structure FOREIGN KEY (fee_structure_id)
                REFERENCES public.fee_structure(id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_invoice_line_structure_item') THEN
        ALTER TABLE public.invoice_line
            ADD CONSTRAINT fk_invoice_line_structure_item FOREIGN KEY (fee_structure_item_id)
                REFERENCES public.fee_structure_item(id);
    END IF;
END $$;
