-- ============================================================================
-- Edupack ERP - V64: Asset disposal loss account correction
-- ============================================================================
-- V61 intended to seed 5900 as "Loss on Disposal of Assets", but 5900 already
-- exists in the V53 chart of accounts as "Travel and Transport". Seed a
-- dedicated account (5950) and repoint the asset posting profiles to it.

INSERT INTO public.chart_of_accounts
    (account_number, account_name, account_type, normal_balance, description,
     is_postable, is_control, active, deleted)
SELECT '5950', 'Loss on Disposal of Assets', 'EXPENSE', 'DEBIT',
       'Loss recognised on disposal or scrapping of fixed assets',
       true, false, true, false
WHERE NOT EXISTS (SELECT 1 FROM public.chart_of_accounts c WHERE c.account_number = '5950');

UPDATE public.chart_of_accounts
   SET status = coalesce(status, 'ACTIVE'),
       financial_category_class_id = coalesce(financial_category_class_id,
           (SELECT id FROM public.finance_category_class WHERE name = 'Expenses' LIMIT 1)),
       financial_category_sub_class_id = coalesce(financial_category_sub_class_id,
           (SELECT id FROM public.finance_category_sub_class WHERE name = 'Operating Expenses' LIMIT 1)),
       financial_category_id = coalesce(financial_category_id,
           (SELECT id FROM public.finance_account_category WHERE name = 'Operating Expenses' LIMIT 1))
 WHERE account_number = '5950';

INSERT INTO public.ledger_account
    (account_number, account_name, account_type, normal_balance,
     opening_balance, current_balance, fiscal_year_id, parent_account_id, description)
SELECT c.account_number, c.account_name, c.account_type, c.normal_balance,
       0, 0, fy.id, c.id, c.description
FROM public.chart_of_accounts c
CROSS JOIN public.fiscal_year fy
WHERE fy.status = 'OPEN'
  AND c.account_number = '5950'
  AND NOT EXISTS (
      SELECT 1 FROM public.ledger_account la
      WHERE la.account_number = c.account_number AND la.fiscal_year_id = fy.id
  );

UPDATE public.asset_posting_profile
   SET disposal_loss_account_number = '5950'
 WHERE disposal_loss_account_number = '5900';
