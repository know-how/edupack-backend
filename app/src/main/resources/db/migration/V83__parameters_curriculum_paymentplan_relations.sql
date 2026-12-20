-- ============================================================================
-- V83: Parameters, Curriculum and Payment Plan relationship hardening.
-- Adds missing referential constraints where existing rows are valid and
-- supporting join indexes for the read-only relation mappings.
-- ============================================================================
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_bank_currency') THEN
        ALTER TABLE public.banks
            ADD CONSTRAINT fk_bank_currency FOREIGN KEY (currency_id)
                REFERENCES public.system_currency(id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_payment_method_bank') THEN
        ALTER TABLE public.payment_method
            ADD CONSTRAINT fk_payment_method_bank FOREIGN KEY (bank_id)
                REFERENCES public.banks(id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_campus_country_name') THEN
        ALTER TABLE public.campus
            ADD CONSTRAINT fk_campus_country_name FOREIGN KEY (country)
                REFERENCES public.country(name) ON UPDATE CASCADE ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_school_account_bank_name') THEN
        ALTER TABLE public.school_account
            ADD CONSTRAINT fk_school_account_bank_name FOREIGN KEY (bank)
                REFERENCES public.banks(name) ON UPDATE CASCADE ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_accreditation_institute') THEN
        ALTER TABLE public.accreditation
            ADD CONSTRAINT fk_accreditation_institute FOREIGN KEY (institute_id)
                REFERENCES public.institute(id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_institute_value_institute') THEN
        ALTER TABLE public.institute_value
            ADD CONSTRAINT fk_institute_value_institute FOREIGN KEY (institute_id)
                REFERENCES public.institute(id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_legal_entity_institute') THEN
        ALTER TABLE public.legal_entity
            ADD CONSTRAINT fk_legal_entity_institute FOREIGN KEY (institute_id)
                REFERENCES public.institute(id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_curriculum_class_instructor') THEN
        ALTER TABLE public.curriculum_class
            ADD CONSTRAINT fk_curriculum_class_instructor FOREIGN KEY (instructor_id)
                REFERENCES public.human_resource_employee(id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_curriculum_class_academic_year') THEN
        ALTER TABLE public.curriculum_class
            ADD CONSTRAINT fk_curriculum_class_academic_year FOREIGN KEY (academic_year_id)
                REFERENCES public.admission_academic_year(id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_curriculum_class_semester') THEN
        ALTER TABLE public.curriculum_class
            ADD CONSTRAINT fk_curriculum_class_semester FOREIGN KEY (semester_id)
                REFERENCES public.admission_semester(id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_payment_plan_account') THEN
        ALTER TABLE public.payment_plan
            ADD CONSTRAINT fk_payment_plan_account FOREIGN KEY (account_number)
                REFERENCES public.student_account(account_number) ON UPDATE CASCADE ON DELETE RESTRICT;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_payment_plan_tariff') THEN
        ALTER TABLE public.payment_plan
            ADD CONSTRAINT fk_payment_plan_tariff FOREIGN KEY (tariff_code)
                REFERENCES public.payment_plan_tariff(tariff_code) ON UPDATE CASCADE ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_pp_payment_account') THEN
        ALTER TABLE public.payment_plan_payment
            ADD CONSTRAINT fk_pp_payment_account FOREIGN KEY (account_number)
                REFERENCES public.student_account(account_number) ON UPDATE CASCADE ON DELETE RESTRICT;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_pp_reversal_account') THEN
        ALTER TABLE public.payment_plan_reversal
            ADD CONSTRAINT fk_pp_reversal_account FOREIGN KEY (account_number)
                REFERENCES public.student_account(account_number) ON UPDATE CASCADE ON DELETE RESTRICT;
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS idx_bank_country_code ON public.banks(country_code);
CREATE INDEX IF NOT EXISTS idx_bank_currency ON public.banks(currency_id);
CREATE INDEX IF NOT EXISTS idx_payment_method_bank ON public.payment_method(bank_id);
CREATE INDEX IF NOT EXISTS idx_payment_method_country ON public.payment_method(country_code);
CREATE INDEX IF NOT EXISTS idx_campus_country ON public.campus(country);
CREATE INDEX IF NOT EXISTS idx_campus_legal_entity ON public.campus(legal_entity_id);
CREATE INDEX IF NOT EXISTS idx_school_account_bank ON public.school_account(bank);
CREATE INDEX IF NOT EXISTS idx_holidays_country_code ON public.holidays(country_code);
CREATE INDEX IF NOT EXISTS idx_holiday_gen_history_country ON public.holiday_generation_history(country_code);
CREATE INDEX IF NOT EXISTS idx_accreditation_institute ON public.accreditation(institute_id);
CREATE INDEX IF NOT EXISTS idx_institute_value_institute ON public.institute_value(institute_id);
CREATE INDEX IF NOT EXISTS idx_legal_entity_institute ON public.legal_entity(institute_id);
CREATE INDEX IF NOT EXISTS idx_curriculum_class_instructor ON public.curriculum_class(instructor_id);
CREATE INDEX IF NOT EXISTS idx_curriculum_class_academic_year ON public.curriculum_class(academic_year_id);
CREATE INDEX IF NOT EXISTS idx_curriculum_class_semester ON public.curriculum_class(semester_id);
CREATE INDEX IF NOT EXISTS idx_payment_plan_account ON public.payment_plan(account_number);
CREATE INDEX IF NOT EXISTS idx_payment_plan_tariff ON public.payment_plan(tariff_code);
CREATE INDEX IF NOT EXISTS idx_pp_payment_account ON public.payment_plan_payment(account_number);
CREATE INDEX IF NOT EXISTS idx_pp_payment_receipt ON public.payment_plan_payment(receipt_number);
CREATE INDEX IF NOT EXISTS idx_pp_reversal_account ON public.payment_plan_reversal(account_number);
CREATE INDEX IF NOT EXISTS idx_pp_reversal_receipt ON public.payment_plan_reversal(receipt_number);
