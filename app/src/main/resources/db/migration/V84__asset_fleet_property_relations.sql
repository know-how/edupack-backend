-- ============================================================================
-- V84: Asset / Fleet / Property relationship hardening.
-- Adds foreign keys for safely-validated cross-module links and join indexes.
-- ============================================================================
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_asset_acquisition_journal') THEN
        ALTER TABLE public.asset ADD CONSTRAINT fk_asset_acquisition_journal
            FOREIGN KEY (acquisition_journal_entry_id) REFERENCES public.journal_entry(id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_asset_disposal_journal') THEN
        ALTER TABLE public.asset ADD CONSTRAINT fk_asset_disposal_journal
            FOREIGN KEY (disposal_journal_entry_id) REFERENCES public.journal_entry(id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_asset_book_txn_fiscal_year') THEN
        ALTER TABLE public.asset_book_transaction ADD CONSTRAINT fk_asset_book_txn_fiscal_year
            FOREIGN KEY (fiscal_year_id) REFERENCES public.fiscal_year(id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_asset_book_txn_journal') THEN
        ALTER TABLE public.asset_book_transaction ADD CONSTRAINT fk_asset_book_txn_journal
            FOREIGN KEY (journal_entry_id) REFERENCES public.journal_entry(id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_asset_book_txn_campus') THEN
        ALTER TABLE public.asset_book_transaction ADD CONSTRAINT fk_asset_book_txn_campus
            FOREIGN KEY (campus_id) REFERENCES public.campus(id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_asset_book_txn_cost_center') THEN
        ALTER TABLE public.asset_book_transaction ADD CONSTRAINT fk_asset_book_txn_cost_center
            FOREIGN KEY (cost_center_id) REFERENCES public.cost_center(id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_asset_disposal_journal') THEN
        ALTER TABLE public.asset_disposal ADD CONSTRAINT fk_asset_disposal_journal
            FOREIGN KEY (journal_entry_id) REFERENCES public.journal_entry(id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_asset_impairment_campus') THEN
        ALTER TABLE public.asset_impairment ADD CONSTRAINT fk_asset_impairment_campus
            FOREIGN KEY (campus_id) REFERENCES public.campus(id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_asset_impairment_cost_center') THEN
        ALTER TABLE public.asset_impairment ADD CONSTRAINT fk_asset_impairment_cost_center
            FOREIGN KEY (cost_center_id) REFERENCES public.cost_center(id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_asset_impairment_journal') THEN
        ALTER TABLE public.asset_impairment ADD CONSTRAINT fk_asset_impairment_journal
            FOREIGN KEY (journal_entry_id) REFERENCES public.journal_entry(id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_asset_maintenance_journal') THEN
        ALTER TABLE public.asset_maintenance ADD CONSTRAINT fk_asset_maintenance_journal
            FOREIGN KEY (journal_entry_id) REFERENCES public.journal_entry(id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_asset_maintenance_budget') THEN
        ALTER TABLE public.asset_maintenance ADD CONSTRAINT fk_asset_maintenance_budget
            FOREIGN KEY (budget_id) REFERENCES public.finance_budget(id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_asset_transfer_journal') THEN
        ALTER TABLE public.asset_transfer ADD CONSTRAINT fk_asset_transfer_journal
            FOREIGN KEY (journal_entry_id) REFERENCES public.journal_entry(id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_vehicle_expense_budget') THEN
        ALTER TABLE public.vehicle_expense ADD CONSTRAINT fk_vehicle_expense_budget
            FOREIGN KEY (budget_id) REFERENCES public.finance_budget(id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_vehicle_expense_journal') THEN
        ALTER TABLE public.vehicle_expense ADD CONSTRAINT fk_vehicle_expense_journal
            FOREIGN KEY (journal_entry_id) REFERENCES public.journal_entry(id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_vehicle_expense_maintenance') THEN
        ALTER TABLE public.vehicle_expense ADD CONSTRAINT fk_vehicle_expense_maintenance
            FOREIGN KEY (asset_maintenance_id) REFERENCES public.asset_maintenance(id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_property_component_asset') THEN
        ALTER TABLE public.property_component ADD CONSTRAINT fk_property_component_asset
            FOREIGN KEY (asset_id) REFERENCES public.asset(id) ON DELETE RESTRICT;
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS idx_asset_acquisition_journal ON public.asset(acquisition_journal_entry_id);
CREATE INDEX IF NOT EXISTS idx_asset_disposal_journal ON public.asset(disposal_journal_entry_id);
CREATE INDEX IF NOT EXISTS idx_asset_parent ON public.asset(parent_asset_id);
CREATE INDEX IF NOT EXISTS idx_asset_budget ON public.asset(budget_id);
CREATE INDEX IF NOT EXISTS idx_asset_book_txn_fiscal_year ON public.asset_book_transaction(fiscal_year_id);
CREATE INDEX IF NOT EXISTS idx_asset_book_txn_journal ON public.asset_book_transaction(journal_entry_id);
CREATE INDEX IF NOT EXISTS idx_asset_book_txn_campus ON public.asset_book_transaction(campus_id);
CREATE INDEX IF NOT EXISTS idx_asset_book_txn_cost_center ON public.asset_book_transaction(cost_center_id);
CREATE INDEX IF NOT EXISTS idx_asset_disposal_journal ON public.asset_disposal(journal_entry_id);
CREATE INDEX IF NOT EXISTS idx_asset_impairment_journal ON public.asset_impairment(journal_entry_id);
CREATE INDEX IF NOT EXISTS idx_asset_maintenance_journal ON public.asset_maintenance(journal_entry_id);
CREATE INDEX IF NOT EXISTS idx_asset_maintenance_budget ON public.asset_maintenance(budget_id);
CREATE INDEX IF NOT EXISTS idx_asset_transfer_journal ON public.asset_transfer(journal_entry_id);
CREATE INDEX IF NOT EXISTS idx_vehicle_asset ON public.vehicle(asset_id);
CREATE INDEX IF NOT EXISTS idx_vehicle_campus ON public.vehicle(campus_id);
CREATE INDEX IF NOT EXISTS idx_vehicle_location ON public.vehicle(location_id);
CREATE INDEX IF NOT EXISTS idx_vehicle_cost_center ON public.vehicle(cost_center_id);
CREATE INDEX IF NOT EXISTS idx_vehicle_expense_budget ON public.vehicle_expense(budget_id);
CREATE INDEX IF NOT EXISTS idx_vehicle_expense_journal ON public.vehicle_expense(journal_entry_id);
CREATE INDEX IF NOT EXISTS idx_vehicle_expense_maintenance ON public.vehicle_expense(asset_maintenance_id);
CREATE INDEX IF NOT EXISTS idx_property_asset ON public.property_detail(asset_id);
CREATE INDEX IF NOT EXISTS idx_property_campus ON public.property_detail(campus_id);
CREATE INDEX IF NOT EXISTS idx_property_location ON public.property_detail(location_id);
CREATE INDEX IF NOT EXISTS idx_property_cost_center ON public.property_detail(cost_center_id);
CREATE INDEX IF NOT EXISTS idx_property_component_asset ON public.property_component(asset_id);
