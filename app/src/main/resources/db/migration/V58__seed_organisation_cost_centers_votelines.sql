-- ============================================================================
-- Edupack ERP - V58: Seed organisation, cost centres and vote-lined budgets
-- ============================================================================
-- Idempotent seed derived from the institution cost-centre mapping:
--   Department -> Sub-Departments -> Sections
--   Department -> Cost Centres (each linked to a department/sub-department and
--                              a module route) -> Vote lines (budget lines)
-- Existing seeded structures are preserved; matching codes/names are skipped.

-- ---------------------------------------------------------------------------
-- 1. Departments
-- ---------------------------------------------------------------------------
INSERT INTO public.human_resource_department
    (code, name, description, active, deleted, version, created_date, last_modified_date)
SELECT v.code, v.name, v.description, true, false, 0, now(), now()
FROM (VALUES
    ('ADMIN', 'Administration', 'Administration department (admissions, events, records, property, hostel, HR, projects, GRC)'),
    ('ACA', 'Academics', 'Academic department (curriculum, examinations, examination board, library, student services)'),
    ('FIN', 'Financial & Accounting', 'Financial and accounting department (billing, fees, GL, fiscalization, receipting, payments, inventory, assets)'),
    ('PRC', 'Procurement', 'Procurement department (procurement operations, vouchers, supplier portal)'),
    ('FLT', 'Fleet', 'Fleet department (fleet operations, transport, vehicle logs and requests)'),
    ('ITS', 'IT & Settings', 'IT and settings department (internal audit, parameters, security, system settings)')
) AS v(code, name, description)
ON CONFLICT DO NOTHING;

-- ---------------------------------------------------------------------------
-- 2. Sub-departments
-- ---------------------------------------------------------------------------
INSERT INTO public.human_resource_sub_department
    (code, name, description, department_id, active, deleted, version, created_date, last_modified_date)
SELECT v.code, v.name, v.description, d.id, true, false, 0, now(), now()
FROM (VALUES
    ('ADM-ADM', 'Admissions & Enrolment', 'Admissions & Enrolment', 'ADMIN'),
    ('ADM-EVT', 'Events & Activities', 'Events & Activities', 'ADMIN'),
    ('ADM-REC', 'Records & Files', 'Records & Files', 'ADMIN'),
    ('ADM-PRO', 'Property & Hostel', 'Property & Hostel', 'ADMIN'),
    ('ADM-HR', 'Human Resource', 'Human Resource', 'ADMIN'),
    ('ACA-CUR', 'Curriculum & Programmes', 'Curriculum & Programmes', 'ACA'),
    ('ACA-EXM', 'Examinations', 'Examinations', 'ACA'),
    ('ACA-LIB', 'Library Services', 'Library Services', 'ACA'),
    ('ACA-STU', 'Student Services', 'Student Services', 'ACA'),
    ('FIN-BIL', 'Billing & Fees', 'Billing & Fees', 'FIN'),
    ('FIN-GL', 'Financials & Treasury', 'Financials & Treasury', 'FIN'),
    ('FIN-CSH', 'Receipting & Payments', 'Receipting & Payments', 'FIN'),
    ('FIN-AST', 'Inventory & Assets', 'Inventory & Assets', 'FIN'),
    ('PRC-OPS', 'Procurement Operations', 'Procurement Operations', 'PRC'),
    ('PRC-VCH', 'Voucher & Supplier', 'Voucher & Supplier', 'PRC'),
    ('FLT-OPS', 'Fleet Operations', 'Fleet Operations', 'FLT'),
    ('FLT-LOG', 'Transport & Logs', 'Transport & Logs', 'FLT'),
    ('ITS-AUD', 'Internal Audit', 'Internal Audit', 'ITS'),
    ('ITS-SYS', 'Systems & Security', 'Systems & Security', 'ITS')
) AS v(code, name, description, department_code)
JOIN public.human_resource_department d ON d.code = v.department_code AND coalesce(d.deleted, false) = false
ON CONFLICT DO NOTHING;

-- ---------------------------------------------------------------------------
-- 3. Sections
-- ---------------------------------------------------------------------------
INSERT INTO public.human_resource_section
    (code, name, description, sub_department_id, active, deleted, version, created_date, last_modified_date)
SELECT v.code, v.name, v.description, sd.id, true, false, 0, now(), now()
FROM (VALUES
    ('ADM-APP', 'Applications', 'Admissions applications processing', 'ADM-ADM'),
    ('ADM-ENR', 'Enrolment', 'Student enrolment', 'ADM-ADM'),
    ('ADM-EVT-PLN', 'Event Planning', 'Institutional event planning', 'ADM-EVT'),
    ('ADM-EVT-OPS', 'Event Operations', 'Event operations and logistics', 'ADM-EVT'),
    ('ADM-FIL', 'File Management', 'Digital file management and records', 'ADM-REC'),
    ('ADM-MOV', 'File Movement', 'Physical file movement registry', 'ADM-REC'),
    ('ADM-PRP', 'Property Management', 'Property register and management', 'ADM-PRO'),
    ('ADM-HST', 'Hostel Management', 'Hostel accommodation management', 'ADM-PRO'),
    ('ADM-HR-REC', 'Recruitment', 'Employee recruitment', 'ADM-HR'),
    ('ADM-HR-PAY', 'Payroll & Leave', 'Payroll and leave administration', 'ADM-HR'),
    ('ACA-CUR-DEV', 'Curriculum Development', 'Curriculum development', 'ACA-CUR'),
    ('ACA-CUR-ACC', 'Accreditation', 'Programme accreditation', 'ACA-CUR'),
    ('ACA-EXM-OPS', 'Exam Operations', 'Examination operations', 'ACA-EXM'),
    ('ACA-EXM-BRD', 'Examination Board', 'Examination board administration', 'ACA-EXM'),
    ('ACA-LIB-CAT', 'Cataloguing', 'Library cataloguing', 'ACA-LIB'),
    ('ACA-LIB-DIG', 'Digital Resources', 'Library digital resources', 'ACA-LIB'),
    ('ACA-STU-WEL', 'Student Welfare', 'Student welfare services', 'ACA-STU'),
    ('ACA-STU-POR', 'Student Portal', 'Student portal services', 'ACA-STU'),
    ('FIN-BIL-INV', 'Invoicing', 'Student invoicing', 'FIN-BIL'),
    ('FIN-BIL-FEE', 'Fees Management', 'Fee structures and items', 'FIN-BIL'),
    ('FIN-GL-ACC', 'General Ledger', 'General ledger and accounting', 'FIN-GL'),
    ('FIN-GL-FIS', 'Fiscalization', 'Fiscalization and tax compliance', 'FIN-GL'),
    ('FIN-CSH-REC', 'Receipting', 'Cash receipts and allocation', 'FIN-CSH'),
    ('FIN-CSH-GTW', 'Payment Gateway', 'Online payment gateway', 'FIN-CSH'),
    ('FIN-CSH-PLN', 'Payment Plans', 'Installment payment plans', 'FIN-CSH'),
    ('FIN-INV', 'Inventory Management', 'Inventory control and stock', 'FIN-AST'),
    ('FIN-AST', 'Asset Management', 'Fixed asset management', 'FIN-AST'),
    ('PRC-PO', 'Purchase Orders', 'Purchase order processing', 'PRC-OPS'),
    ('PRC-VND', 'Vendor Management', 'Vendor management', 'PRC-OPS'),
    ('PRC-VCH-MGT', 'Voucher Management', 'Voucher management', 'PRC-VCH'),
    ('PRC-SUP-POR', 'Supplier Portal', 'Supplier portal services', 'PRC-VCH'),
    ('FLT-MNT', 'Vehicle Maintenance', 'Vehicle maintenance', 'FLT-OPS'),
    ('FLT-FUL', 'Fuel Management', 'Vehicle fuel management', 'FLT-OPS'),
    ('FLT-DAY', 'Vehicle Daily Logs', 'Vehicle daily logs', 'FLT-LOG'),
    ('FLT-REQ', 'Vehicle Requests', 'Vehicle requests', 'FLT-LOG'),
    ('ITS-AUD-PLN', 'Audit Planning', 'Internal audit planning', 'ITS-AUD'),
    ('ITS-AUD-CMP', 'Compliance', 'Compliance monitoring', 'ITS-AUD'),
    ('ITS-PRM', 'Parameters', 'System parameters', 'ITS-SYS'),
    ('ITS-SEC', 'Security', 'Security administration', 'ITS-SYS'),
    ('ITS-SET', 'System Settings', 'System settings and administration', 'ITS-SYS')
) AS v(code, name, description, sub_department_code)
JOIN public.human_resource_sub_department sd ON sd.code = v.sub_department_code AND coalesce(sd.deleted, false) = false
ON CONFLICT DO NOTHING;

-- ---------------------------------------------------------------------------
-- 4. Cost centres linked to departments / sub-departments and module routes
-- ---------------------------------------------------------------------------
INSERT INTO public.cost_center
    (code, name, description, department_id, sub_department_id, module_route,
     active, deleted, version, created_date, last_modified_date)
SELECT v.code, v.name, v.name || ' - seeded cost centre', d.id, sd.id, v.module_route,
       true, false, 0, now(), now()
FROM (VALUES
    -- Administration
    ('CC-ADM-ADM', 'Admissions Cost Center', 'ADMIN', 'ADM-ADM', '/admissions'),
    ('CC-ADM-EVT', 'Events Cost Center', 'ADMIN', 'ADM-EVT', '/events'),
    ('CC-ADM-REC', 'Records & Files Cost Center', 'ADMIN', 'ADM-REC', '/file-management'),
    ('CC-ADM-PRO', 'Property Cost Center', 'ADMIN', 'ADM-PRO', '/property-management'),
    ('CC-ADM-HST', 'Hostel Cost Center', 'ADMIN', 'ADM-PRO', '/hostel-management'),
    ('CC-ADM-HR', 'Human Resource Cost Center', 'ADMIN', 'ADM-HR', '/human-resource'),
    ('CC-ADM-PRJ', 'Projects Cost Center', 'ADMIN', 'ADM-EVT', '/projects'),
    ('CC-ADM-GRC', 'GRC Cost Center', 'ADMIN', 'ADM-REC', '/grc'),
    -- Academics
    ('CC-ACA-CUR', 'Curriculum Cost Center', 'ACA', 'ACA-CUR', '/curriculum'),
    ('CC-ACA-EXM', 'Examinations Cost Center', 'ACA', 'ACA-EXM', '/exams'),
    ('CC-ACA-BRD', 'Examination Board Cost Center', 'ACA', 'ACA-EXM', '/examination-board'),
    ('CC-ACA-LIB', 'Library Cost Center', 'ACA', 'ACA-LIB', '/library'),
    ('CC-ACA-STU', 'Student Services Cost Center', 'ACA', 'ACA-STU', '/students'),
    -- Financial
    ('CC-FIN-BIL', 'Billing Cost Center', 'FIN', 'FIN-BIL', '/billing'),
    ('CC-FIN-FEE', 'Fees Cost Center', 'FIN', 'FIN-BIL', '/fees'),
    ('CC-FIN-GL', 'General Ledger Cost Center', 'FIN', 'FIN-GL', '/financial-management'),
    ('CC-FIN-FIS', 'Fiscalization Cost Center', 'FIN', 'FIN-GL', '/fiscalization'),
    ('CC-FIN-CSH', 'Receipting & Cashier Cost Center', 'FIN', 'FIN-CSH', '/receipts'),
    ('CC-FIN-GTW', 'Payment Gateway Cost Center', 'FIN', 'FIN-CSH', '/payment-gateway'),
    ('CC-FIN-PLN', 'Payment Plan Cost Center', 'FIN', 'FIN-CSH', '/payment-plans'),
    ('CC-FIN-INV', 'Inventory Cost Center', 'FIN', 'FIN-AST', '/inventory'),
    ('CC-FIN-AST', 'Asset Management Cost Center', 'FIN', 'FIN-AST', '/assets'),
    -- Procurement
    ('CC-PRC-OPS', 'Procurement Cost Center', 'PRC', 'PRC-OPS', '/procurement'),
    ('CC-PRC-VCH', 'Voucher Cost Center', 'PRC', 'PRC-VCH', '/vouchers'),
    ('CC-PRC-SUP', 'Supplier Portal Cost Center', 'PRC', 'PRC-VCH', '/suppliers'),
    -- Fleet
    ('CC-FLT-OPS', 'Fleet Operations Cost Center', 'FLT', 'FLT-OPS', '/fleet'),
    ('CC-FLT-LOG', 'Vehicle Logs Cost Center', 'FLT', 'FLT-LOG', '/vehicle-logs'),
    ('CC-FLT-REQ', 'Vehicle Requests Cost Center', 'FLT', 'FLT-LOG', '/vehicle-requests'),
    -- IT & Settings
    ('CC-ITS-AUD', 'Internal Audit Cost Center', 'ITS', 'ITS-AUD', '/internal-audit'),
    ('CC-ITS-SYS', 'IT Systems & Security Cost Center', 'ITS', 'ITS-SYS', '/system-settings')
) AS v(code, name, department_code, sub_department_code, module_route)
JOIN public.human_resource_department d ON d.code = v.department_code AND coalesce(d.deleted, false) = false
LEFT JOIN public.human_resource_sub_department sd
       ON sd.code = v.sub_department_code AND coalesce(sd.deleted, false) = false
ON CONFLICT (code) DO NOTHING;

-- Link pre-existing default cost centres (V4 seed) to the new departments so
-- every cost centre belongs to exactly one department.
UPDATE public.cost_center c SET department_id = d.id
FROM public.human_resource_department d
WHERE d.code = 'ADMIN' AND c.code IN ('MAIN', 'ADMIN') AND c.department_id IS NULL;

UPDATE public.cost_center c SET department_id = d.id, sub_department_id = sd.id
FROM public.human_resource_department d
JOIN public.human_resource_sub_department sd ON sd.code = 'ACA-CUR' AND sd.department_id = d.id
WHERE d.code = 'ACA' AND c.code = 'ACADEMIC' AND c.department_id IS NULL;

UPDATE public.cost_center c SET department_id = d.id, sub_department_id = sd.id
FROM public.human_resource_department d
JOIN public.human_resource_sub_department sd ON sd.code = 'ADM-PRO' AND sd.department_id = d.id
WHERE d.code = 'ADMIN' AND c.code = 'HOSTEL' AND c.department_id IS NULL;

UPDATE public.cost_center c SET department_id = d.id, sub_department_id = sd.id
FROM public.human_resource_department d
JOIN public.human_resource_sub_department sd ON sd.code = 'ITS-SYS' AND sd.department_id = d.id
WHERE d.code = 'ITS' AND c.code = 'ICT' AND c.department_id IS NULL;

-- ---------------------------------------------------------------------------
-- 5. Ensure FY2026 exists, then seed vote lines (budget lines)
-- ---------------------------------------------------------------------------
INSERT INTO public.fiscal_year (year_name, start_date, end_date, status, active, deleted)
SELECT 'FY2026', DATE '2026-01-01', DATE '2026-12-31', 'OPEN', true, false
WHERE NOT EXISTS (SELECT 1 FROM public.fiscal_year WHERE year_name = 'FY2026');

INSERT INTO public.finance_vote_line
    (vote_code, description, cost_center_id, fiscal_year_id, account_number, category,
     budget_amount, status, active, deleted, version, created_date, last_modified_date)
SELECT v.vote_code, v.description, c.id, fy.id, v.account_number, v.category,
       v.budget_amount, 'ACTIVE', true, false, 0, now(), now()
FROM (VALUES
    ('VL-EXM-PRT', 'Exam Printing', 'CC-ACA-EXM', 'Printing', '5800', 15000.00),
    ('VL-EXM-INV', 'Invigilation', 'CC-ACA-EXM', 'Allowances', '5500', 25000.00),
    ('VL-LIB-BKS', 'Library Books', 'CC-ACA-LIB', 'Books', '5800', 30000.00),
    ('VL-FLT-FUL', 'Vehicle Fuel', 'CC-FLT-OPS', 'Fuel', '5900', 45000.00),
    ('VL-FLT-MNT', 'Vehicle Maintenance', 'CC-FLT-OPS', 'Maintenance', '5700', 20000.00),
    ('VL-PRC-VCH', 'Voucher Printing', 'CC-PRC-VCH', 'Printing', '5800', 5000.00),
    ('VL-ITS-LIC', 'Software Licences', 'CC-ITS-SYS', 'IT Licences', '6500', 60000.00),
    ('VL-ADM-HR-TRN', 'Staff Training', 'CC-ADM-HR', 'Training', '6000', 18000.00)
) AS v(vote_code, description, cost_center_code, category, account_number, budget_amount)
JOIN public.cost_center c ON c.code = v.cost_center_code AND coalesce(c.deleted, false) = false
JOIN public.fiscal_year fy ON fy.year_name = 'FY2026' AND coalesce(fy.deleted, false) = false
ON CONFLICT (vote_code) DO NOTHING;
