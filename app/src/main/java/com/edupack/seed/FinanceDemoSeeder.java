package com.edupack.seed;

import com.edupack.admission.Models.AdmissionAcademicYear;
import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.admission.Repositories.AdmissionAcademicYearRepository;
import com.edupack.admission.Repositories.AdmissionStudentRepository;
import com.edupack.billing.Model.BillingRun;
import com.edupack.billing.Model.CreditNote;
import com.edupack.billing.Model.DebitNote;
import com.edupack.billing.Model.Invoice;
import com.edupack.billing.Model.InvoiceLine;
import com.edupack.billing.Model.PaymentAllocation;
import com.edupack.billing.Model.StudentAccount;
import com.edupack.billing.Repositories.BillingRunRepository;
import com.edupack.billing.Repositories.CreditNoteRepository;
import com.edupack.billing.Repositories.DebitNoteRepository;
import com.edupack.billing.Repositories.InvoiceLineRepository;
import com.edupack.billing.Repositories.InvoiceRepository;
import com.edupack.billing.Repositories.PaymentAllocationRepository;
import com.edupack.billing.Repositories.StudentAccountRepository;
import com.edupack.curriculummanagement.Models.CurriculumProgram;
import com.edupack.curriculummanagement.Repositories.CurriculumProgramRepository;
import com.edupack.feesmanagement.Models.FeeItem;
import com.edupack.feesmanagement.Models.Enums.BillingFrequency;
import com.edupack.feesmanagement.Models.Enums.FeeCategory;
import com.edupack.feesmanagement.Models.Enums.FeeStructureStatus;
import com.edupack.feesmanagement.Models.Enums.StudentCategory;
import com.edupack.feesmanagement.Models.FeeStructure;
import com.edupack.feesmanagement.Models.FeeStructureItem;
import com.edupack.feesmanagement.Repositories.FeeItemRepository;
import com.edupack.feesmanagement.Repositories.FeeStructureItemRepository;
import com.edupack.feesmanagement.Repositories.FeeStructureRepository;
import com.edupack.financialcore.Model.ChartOfAccount;
import com.edupack.financialcore.Model.FinanceBudget;
import com.edupack.financialcore.Model.FinanceBudgetAllocation;
import com.edupack.financialcore.Repositories.ChartOfAccountRepository;
import com.edupack.parameters.currency.context.Models.SystemCurrency;
import com.edupack.parameters.currency.context.Repository.SystemCurrencyRepository;
import com.edupack.financialcore.Model.FiscalPeriod;
import com.edupack.financialcore.Model.FiscalYear;
import com.edupack.financialcore.Repositories.FinanceBudgetAllocationRepository;
import com.edupack.financialcore.Repositories.FinanceBudgetRepository;
import com.edupack.financialcore.Repositories.FiscalPeriodRepository;
import com.edupack.financialcore.Repositories.FiscalYearRepository;
import com.edupack.finops.models.FiscalReceipt;
import com.edupack.finops.models.PaymentGatewayTransaction;
import com.edupack.finops.models.PaymentPlanRecord;
import com.edupack.finops.models.ProcurementPurchaseOrderRecord;
import com.edupack.finops.models.ProcurementRequisitionRecord;
import com.edupack.finops.models.VoucherRecord;
import com.edupack.finops.repositories.FiscalReceiptRepository;
import com.edupack.finops.repositories.PaymentGatewayTransactionRepository;
import com.edupack.finops.repositories.PaymentPlanRecordRepository;
import com.edupack.finops.repositories.ProcurementPurchaseOrderRecordRepository;
import com.edupack.finops.repositories.ProcurementRequisitionRecordRepository;
import com.edupack.finops.repositories.VoucherRecordRepository;
import com.edupack.parameters.campus.Models.Campus;
import com.edupack.parameters.campus.Repositories.CampusRepository;
import com.edupack.paymentplan.Model.PaymentPlan;
import com.edupack.paymentplan.Model.PaymentPlanAction;
import com.edupack.paymentplan.Model.PaymentPlanConfig;
import com.edupack.paymentplan.Model.PaymentPlanInstallment;
import com.edupack.paymentplan.Model.PaymentPlanNotice;
import com.edupack.paymentplan.Model.PaymentPlanPayment;
import com.edupack.paymentplan.Model.PaymentPlanTariff;
import com.edupack.paymentplan.Repositories.ActionRepository;
import com.edupack.paymentplan.Repositories.ConfigRepository;
import com.edupack.paymentplan.Repositories.InstallmentRepository;
import com.edupack.paymentplan.Repositories.NoticeRepository;
import com.edupack.paymentplan.Repositories.PaymentPlanRepository;
import com.edupack.paymentplan.Repositories.PaymentRepository;
import com.edupack.paymentplan.Repositories.TariffRepository;
import com.edupack.receipting.Models.Receipt;
import com.edupack.receipting.Repositories.ReceiptRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class FinanceDemoSeeder {

    private final AdmissionStudentRepository studentRepository;
    private final AdmissionAcademicYearRepository academicYearRepository;
    private final CampusRepository campusRepository;
    private final CurriculumProgramRepository curriculumProgramRepository;
    private final FeeItemRepository feeItemRepository;
    private final FeeStructureRepository feeStructureRepository;
    private final FeeStructureItemRepository feeStructureItemRepository;
    private final ChartOfAccountRepository chartOfAccountRepository;
    private final SystemCurrencyRepository systemCurrencyRepository;
    private final StudentAccountRepository studentAccountRepository;
    private final BillingRunRepository billingRunRepository;
    private final InvoiceRepository invoiceRepository;
    private final InvoiceLineRepository invoiceLineRepository;
    private final PaymentAllocationRepository paymentAllocationRepository;
    private final ReceiptRepository receiptRepository;
    private final CreditNoteRepository creditNoteRepository;
    private final DebitNoteRepository debitNoteRepository;
    private final FiscalYearRepository fiscalYearRepository;
    private final FiscalPeriodRepository fiscalPeriodRepository;
    private final FinanceBudgetRepository financeBudgetRepository;
    private final FinanceBudgetAllocationRepository financeBudgetAllocationRepository;
    private final ConfigRepository paymentPlanConfigRepository;
    private final TariffRepository paymentPlanTariffRepository;
    private final PaymentPlanRepository paymentPlanRepository;
    private final InstallmentRepository installmentRepository;
    private final PaymentRepository paymentRepository;
    private final NoticeRepository noticeRepository;
    private final ActionRepository actionRepository;
    private final VoucherRecordRepository voucherRecordRepository;
    private final FiscalReceiptRepository fiscalReceiptRepository;
    private final PaymentGatewayTransactionRepository paymentGatewayTransactionRepository;
    private final PaymentPlanRecordRepository paymentPlanRecordRepository;
    private final ProcurementRequisitionRecordRepository procurementRequisitionRecordRepository;
    private final ProcurementPurchaseOrderRecordRepository procurementPurchaseOrderRecordRepository;

    public void seed() {
        seedFiscalAndFees();
        seedBilling();
        seedPaymentPlans();
        seedFinOpsRecords();
        log.info("[demo-seed] Finance extras: fiscal periods, fee structures, student accounts/invoices/receipts/notes, payment plans, finops records");
    }

    private void seedFiscalAndFees() {
        List<FiscalYear> years = fiscalYearRepository.findAll();
        FiscalYear fiscalYear = years.isEmpty() ? null : years.get(0);
        if (fiscalPeriodRepository.count() == 0 && fiscalYear != null) {
            String[][] periods = {
                    {"H1 2026", "2026-01-01", "2026-06-30"},
                    {"H2 2026", "2026-07-01", "2026-12-31"}
            };
            for (String[] p : periods) {
                FiscalPeriod period = new FiscalPeriod();
                period.setFiscalYearId(fiscalYear.getId());
                period.setName(p[0]);
                period.setStartDate(LocalDate.parse(p[1]));
                period.setEndDate(LocalDate.parse(p[2]));
                period.setStatus("OPEN");
                fiscalPeriodRepository.save(period);
            }
        }
        if (financeBudgetAllocationRepository.count() == 0) {
            List<FinanceBudget> budgets = financeBudgetRepository.findAll();
            if (!budgets.isEmpty()) {
                FinanceBudget budget = budgets.get(0);
                String[][] allocations = {
                        {"DEPARTMENT", "Finance", "FIN", "250000"},
                        {"DEPARTMENT", "Human Resources", "ADM-HR", "120000"},
                        {"DEPARTMENT", "Academic Affairs", "ACA", "480000"},
                        {"DEPARTMENT", "ICT Services", "ITS", "160000"},
                        {"COST_CENTER", "General Ledger", "CC-FIN-GL", "90000"}
                };
                int i = 0;
                for (String[] a : allocations) {
                    FinanceBudgetAllocation allocation = new FinanceBudgetAllocation();
                    allocation.setBudgetId(budget.getId());
                    allocation.setUnitType(a[0]);
                    allocation.setUnitId((long) (i + 1));
                    allocation.setUnitName(a[1]);
                    allocation.setUnitCode(a[2]);
                    allocation.setParentUnitName("Edupack University");
                    allocation.setAmount(new BigDecimal(a[3]));
                    allocation.setAllocationPercent(new BigDecimal("20.0000"));
                    allocation.setNotes("Seeded budget allocation");
                    financeBudgetAllocationRepository.save(allocation);
                    i++;
                }
            }
        }
        if (feeStructureRepository.count() == 0) {
            List<CurriculumProgram> programmes = curriculumProgramRepository.findAll();
            List<AdmissionAcademicYear> academicYears = academicYearRepository.findAll();
            AdmissionAcademicYear academicYear = academicYears.isEmpty() ? null : academicYears.get(0);
            List<FeeItem> items = new ArrayList<>(feeItemRepository.findAll());
            ChartOfAccount tuitionAccount = chartOfAccountRepository.findByAccountNumberIgnoreCaseAndDeletedFalse("4100")
                    .or(() -> chartOfAccountRepository.findByDeletedFalseOrderByAccountNumberAsc().stream().findFirst()).orElse(null);
            ChartOfAccount examAccount = chartOfAccountRepository.findByAccountNumberIgnoreCaseAndDeletedFalse("4300")
                    .or(() -> chartOfAccountRepository.findByDeletedFalseOrderByAccountNumberAsc().stream().findFirst()).orElse(null);
            ChartOfAccount regAccount = chartOfAccountRepository.findByAccountNumberIgnoreCaseAndDeletedFalse("4400")
                    .or(() -> chartOfAccountRepository.findByDeletedFalseOrderByAccountNumberAsc().stream().findFirst()).orElse(null);
            if (items.isEmpty()) {
                FeeItem tuition = new FeeItem();
                tuition.setFeeCode("TUITION");
                tuition.setName("Tuition Fee");
                tuition.setDescription("Standard tuition");
                tuition.setCategory(FeeCategory.TUITION);
                tuition.setRefundable(false);
                tuition.setGlAccount(tuitionAccount);
                tuition.setActive(true);
                tuition.setDeleted(false);
                items.add(feeItemRepository.save(tuition));
                FeeItem exam = new FeeItem();
                exam.setFeeCode("EXAM");
                exam.setName("Examination Fee");
                exam.setDescription("Examination administration");
                exam.setCategory(FeeCategory.EXAMINATION);
                exam.setRefundable(false);
                exam.setGlAccount(examAccount);
                exam.setActive(true);
                exam.setDeleted(false);
                items.add(feeItemRepository.save(exam));
                FeeItem registration = new FeeItem();
                registration.setFeeCode("REG");
                registration.setName("Registration Fee");
                registration.setDescription("Semester registration and administration");
                registration.setCategory(FeeCategory.LEVY);
                registration.setRefundable(false);
                registration.setGlAccount(regAccount);
                registration.setActive(true);
                registration.setDeleted(false);
                items.add(feeItemRepository.save(registration));
            }
            SystemCurrency currency = systemCurrencyRepository.findByDefaultCurrencyTrue()
                    .orElseGet(() -> systemCurrencyRepository.findAll().stream().findFirst().orElse(null));
            int i = 0;
            for (CurriculumProgram programme : programmes) {
                FeeStructure structure = new FeeStructure();
                structure.setName(programme.getCode() + " - Year 1 Fees 2026");
                structure.setProgram(programme);
                structure.setAdmissionAcademicYear(academicYear);
                structure.setCurrency(currency);
                structure.setYearOfStudy(1);
                structure.setStudentCategory(StudentCategory.LOCAL);
                structure.setStatus(FeeStructureStatus.ACTIVE);
                structure.setStructureVersion(1);
                structure.setEffectiveFrom(LocalDate.now());
                structure.setActive(true);
                structure.setDeleted(false);
                structure = feeStructureRepository.save(structure);
                FeeItem tuition = items.get(0);
                FeeItem exam = items.size() > 1 ? items.get(1) : items.get(0);
                FeeStructureItem tuitionItem = new FeeStructureItem();
                tuitionItem.setFeeStructure(structure);
                tuitionItem.setFeeItem(tuition);
                tuitionItem.setAmount(new BigDecimal(i % 2 == 0 ? "1400.0000" : "1250.0000"));
                tuitionItem.setMandatory(true);
                tuitionItem.setBillingFrequency(BillingFrequency.PER_YEAR);
                tuitionItem.setSortOrder(0);
                tuitionItem.setActive(true);
                tuitionItem.setDeleted(false);
                feeStructureItemRepository.save(tuitionItem);
                FeeStructureItem examItem = new FeeStructureItem();
                examItem.setFeeStructure(structure);
                examItem.setFeeItem(exam);
                examItem.setAmount(new BigDecimal("150.0000"));
                examItem.setMandatory(true);
                examItem.setBillingFrequency(BillingFrequency.ONCE_OFF);
                examItem.setSortOrder(1);
                examItem.setActive(true);
                examItem.setDeleted(false);
                feeStructureItemRepository.save(examItem);
                if (items.size() > 2) {
                    FeeStructureItem regItem = new FeeStructureItem();
                    regItem.setFeeStructure(structure);
                    regItem.setFeeItem(items.get(2));
                    regItem.setAmount(new BigDecimal("100.0000"));
                    regItem.setMandatory(true);
                    regItem.setBillingFrequency(BillingFrequency.ONCE_OFF);
                    regItem.setSortOrder(2);
                    regItem.setActive(true);
                    regItem.setDeleted(false);
                    feeStructureItemRepository.save(regItem);
                }
                i++;
            }
        }
    }

    private void seedBilling() {
        List<AdmissionStudent> students = studentRepository.findAll();
        List<Campus> campuses = campusRepository.findAll();
        Long campusId = campuses.isEmpty() ? null : campuses.get(0).getId();
        if (studentAccountRepository.count() == 0) {
            int i = 1;
            for (AdmissionStudent student : students) {
                StudentAccount account = new StudentAccount();
                account.setAccountNumber("SA-2026-" + String.format("%04d", i));
                account.setStudentId(student.getId());
                account.setCampusId(campusId);
                account.setCurrency("USD");
                account.setStatus("ACTIVE");
                account.setCreditLimit(new BigDecimal("500.0000"));
                studentAccountRepository.save(account);
                i++;
            }
        }
        if (billingRunRepository.count() == 0) {
            FiscalYear fiscalYear = fiscalYearRepository.findAll().stream().findFirst().orElse(null);
            AdmissionAcademicYear academicYear = academicYearRepository.findAll().stream().findFirst().orElse(null);
            BillingRun run = new BillingRun();
            run.setRunNumber("BR-2026-001");
            run.setRunName("2026 Semester 1 Tuition Billing");
            run.setRunType("TUITION");
            run.setStatus("COMPLETED");
            run.setFiscalYearId(fiscalYear == null ? null : fiscalYear.getId());
            run.setAcademicYearId(academicYear == null ? null : academicYear.getId());
            run.setRunDate(LocalDate.now().minusDays(15));
            billingRunRepository.save(run);
        }
        List<StudentAccount> accounts = studentAccountRepository.findAll();
        if (invoiceRepository.count() == 0 && !accounts.isEmpty()) {
            BillingRun run = billingRunRepository.findAll().stream().findFirst().orElse(null);
            int i = 1;
            for (StudentAccount account : accounts) {
                AdmissionStudent student = students.stream()
                        .filter(s -> account.getStudentId() != null && account.getStudentId().equals(s.getId()))
                        .findFirst().orElse(null);
                if (student == null) {
                    continue;
                }
                Invoice invoice = new Invoice();
                invoice.setInvoiceNumber("INV-2026-" + String.format("%04d", i));
                invoice.setStudentAccount(account);
                invoice.setBillingRun(run);
                invoice.setFiscalYearId(run == null ? null : run.getFiscalYearId());
                invoice.setInvoiceDate(LocalDate.now().minusDays(10));
                invoice.setDueDate(LocalDate.now().plusDays(20));
                invoice.setCurrency("USD");
                invoice.setSubtotal(new BigDecimal("1550.0000"));
                invoice.setTotalAmount(new BigDecimal("1550.0000"));
                BigDecimal paid = i % 3 == 0 ? new BigDecimal("500.0000") : (i % 3 == 1 ? BigDecimal.ZERO : new BigDecimal("1550.0000"));
                invoice.setTotalPaid(paid);
                invoice.setStatus(i % 3 == 1 ? "ISSUED" : (i % 3 == 2 ? "PARTIALLY_PAID" : "PAID"));
                invoice.setNotes("Semester 1 2026 tuition and examination fees");
                invoice = invoiceRepository.save(invoice);

                InvoiceLine tuitionLine = new InvoiceLine();
                tuitionLine.setInvoice(invoice);
                tuitionLine.setLineNumber(1);
                tuitionLine.setLineType("TUITION");
                tuitionLine.setDescription("Semester 1 tuition fee");
                tuitionLine.setQuantity(BigDecimal.ONE);
                tuitionLine.setUnitAmount(new BigDecimal("1400.0000"));
                tuitionLine.setLineAmount(new BigDecimal("1400.0000"));
                invoiceLineRepository.save(tuitionLine);
                InvoiceLine examLine = new InvoiceLine();
                examLine.setInvoice(invoice);
                examLine.setLineNumber(2);
                examLine.setLineType("OTHER");
                examLine.setDescription("Examination fee");
                examLine.setQuantity(BigDecimal.ONE);
                examLine.setUnitAmount(new BigDecimal("150.0000"));
                examLine.setLineAmount(new BigDecimal("150.0000"));
                invoiceLineRepository.save(examLine);

                if (paid.compareTo(BigDecimal.ZERO) > 0) {
                    Receipt receipt = new Receipt();
                    receipt.setReceiptNumber("RCP-2026-" + String.format("%04d", i));
                    receipt.setStudentAccountId(account.getId());
                    receipt.setPayerName(student.getFirstname() + " " + student.getLastname());
                    receipt.setReceiptDate(LocalDate.now().minusDays(5));
                    receipt.setTotalAmount(paid);
                    receipt.setPaymentMethod(i % 2 == 0 ? "BANK_TRANSFER" : "CASH");
                    receipt.setPaymentReference("REF-RCP-" + String.format("%04d", i));
                    receipt.setBankDepositAccount("1002345678");
                    receipt.setStatus("GENERATED");
                    receipt.setRemarks("Seeded fee payment");
                    receipt = receiptRepository.save(receipt);

                    PaymentAllocation allocation = new PaymentAllocation();
                    allocation.setAllocationNumber("ALLOC-2026-" + String.format("%04d", i));
                    allocation.setStudentAccount(account);
                    allocation.setInvoice(invoice);
                    allocation.setPaymentMethod(receipt.getPaymentMethod());
                    allocation.setPaymentDate(receipt.getReceiptDate());
                    allocation.setAmount(paid);
                    allocation.setSourceDocumentType("RECEIPT");
                    allocation.setSourceDocumentId(receipt.getId());
                    allocation.setReceiptId(receipt.getId());
                    allocation.setNotes("Allocated to invoice " + invoice.getInvoiceNumber());
                    paymentAllocationRepository.save(allocation);
                }
                i++;
            }
        }
        if (creditNoteRepository.count() == 0 && !invoiceRepository.findAll().isEmpty()) {
            Invoice invoice = invoiceRepository.findAll().get(0);
            CreditNote note = new CreditNote();
            note.setCreditNoteNumber("CN-2026-001");
            note.setStudentAccount(invoice.getStudentAccount());
            note.setInvoice(invoice);
            note.setReason("DISCOUNT");
            note.setNoteDate(LocalDate.now().minusDays(2));
            note.setTotalAmount(new BigDecimal("100.0000"));
            note.setStatus("APPROVED");
            creditNoteRepository.save(note);
        }
        if (debitNoteRepository.count() == 0 && invoiceRepository.findAll().size() > 1) {
            Invoice invoice = invoiceRepository.findAll().get(1);
            DebitNote note = new DebitNote();
            note.setDebitNoteNumber("DN-2026-001");
            note.setStudentAccount(invoice.getStudentAccount());
            note.setInvoice(invoice);
            note.setReason("UNDERCHARGE");
            note.setNoteDate(LocalDate.now().minusDays(1));
            note.setTotalAmount(new BigDecimal("25.0000"));
            note.setStatus("DRAFT");
            debitNoteRepository.save(note);
        }
    }

    private void seedPaymentPlans() {
        if (paymentPlanConfigRepository.count() == 0) {
            PaymentPlanConfig config = new PaymentPlanConfig();
            config.setNumberOfPlans(2);
            config.setFirstNoticeDays(7);
            config.setSecondNoticeDays(14);
            config.setSummonDays(30);
            paymentPlanConfigRepository.save(config);
        }
        if (paymentPlanTariffRepository.count() == 0) {
            PaymentPlanTariff tariff = new PaymentPlanTariff();
            tariff.setTariffCode("STD-PLAN");
            tariff.setTariffName("Standard Student Payment Plan");
            tariff.setMinAmount(new BigDecimal("500.0000"));
            tariff.setMaxPeriod(6);
            paymentPlanTariffRepository.save(tariff);
        }
        if (paymentPlanRepository.count() == 0 && !studentAccountRepository.findAll().isEmpty()) {
            StudentAccount account = studentAccountRepository.findAll().get(0);
            AdmissionStudent student = studentRepository.findById(account.getStudentId()).orElse(null);
            if (student != null) {
                PaymentPlan plan = new PaymentPlan();
                plan.setPlanNumber("PP-2026-001");
                plan.setAccountNumber(account.getAccountNumber());
                plan.setCustomerName(student.getFirstname() + " " + student.getLastname());
                plan.setTariffCode("STD-PLAN");
                plan.setDebt(new BigDecimal("1350.0000"));
                plan.setRepaymentPeriod(4);
                plan.setStartDate(LocalDate.now().minusDays(10));
                plan.setEndDate(LocalDate.now().plusMonths(4));
                plan.setDeposit(new BigDecimal("300.0000"));
                plan.setCredit(new BigDecimal("50.0000"));
                plan.setPlanStatus("ACTIVE");
                plan = paymentPlanRepository.save(plan);
                for (int n = 1; n <= 4; n++) {
                    PaymentPlanInstallment installment = new PaymentPlanInstallment();
                    installment.setPlan(plan);
                    installment.setInstallmentNumber(n);
                    installment.setDueDate(plan.getStartDate().plusMonths(n));
                    installment.setAmountDue(new BigDecimal("337.5000"));
                    installment.setAmountPaid(n == 1 ? new BigDecimal("337.5000") : BigDecimal.ZERO);
                    installment.setStatus(n == 1 ? "PAID" : "PENDING");
                    installmentRepository.save(installment);
                }
                PaymentPlanPayment payment = new PaymentPlanPayment();
                payment.setPlan(plan);
                payment.setAccountNumber(account.getAccountNumber());
                payment.setDatePaid(LocalDate.now().minusDays(2));
                payment.setAmount(new BigDecimal("337.5000"));
                payment.setPurpose("First installment");
                payment.setReceiptNumber("RCP-2026-0001");
                payment.setStatus("ACTIVE");
                paymentRepository.save(payment);

                PaymentPlanNotice notice = new PaymentPlanNotice();
                notice.setPlan(plan);
                notice.setNoticeNumber(1);
                notice.setNoticeInitiator("Finance Office");
                notice.setStartDate(LocalDate.now().minusDays(5));
                notice.setEndDate(LocalDate.now().plusDays(5));
                noticeRepository.save(notice);

                PaymentPlanAction action = new PaymentPlanAction();
                action.setPlan(plan);
                action.setActionDate(LocalDate.now().minusDays(10));
                action.setAction("PLAN_CREATED");
                action.setNotes("Standard 4-installment plan approved");
                action.setActionedBy("finance.manager@edupack.local");
                actionRepository.save(action);
            }
        }
    }

    private void seedFinOpsRecords() {
        if (voucherRecordRepository.count() == 0) {
            String[][] vouchers = {
                    {"VR-2026-101", "PAYMENT", "Office Suppliers Ltd", "2450.00", "APPROVED"},
                    {"VR-2026-102", "PAYMENT", "TechServe Systems", "1890.00", "PAID"},
                    {"VR-2026-103", "JOURNAL", "Utilities Fund", "760.50", "DRAFT"}
            };
            int i = 0;
            for (String[] v : vouchers) {
                VoucherRecord voucher = new VoucherRecord();
                voucher.setVoucherNumber(v[0]);
                voucher.setVoucherType(v[1]);
                voucher.setPayee(v[2]);
                voucher.setAmount(new BigDecimal(v[3]));
                voucher.setBaseAmount(new BigDecimal(v[3]));
                voucher.setStatus(v[4]);
                voucher.setVoucherDate(LocalDate.now().minusDays(12 - i * 3L));
                voucher.setNarration("Seeded " + v[1].toLowerCase() + " voucher for " + v[2]);
                voucherRecordRepository.save(voucher);
                i++;
            }
        }
        if (fiscalReceiptRepository.count() == 0) {
            List<Invoice> invoices = invoiceRepository.findAll();
            int i = 0;
            for (Invoice invoice : invoices) {
                if (i >= 6) {
                    break;
                }
                FiscalReceipt receipt = new FiscalReceipt();
                receipt.setReceiptNumber("FD-RCP-2026-" + String.format("%03d", i + 1));
                receipt.setInvoiceNumber(invoice.getInvoiceNumber());
                receipt.setCustomerName(invoice.getStudentAccount() == null ? "Student"
                        : invoice.getStudentAccount().getAccountNumber());
                receipt.setAmount(invoice.getTotalPaid() == null || invoice.getTotalPaid().compareTo(BigDecimal.ZERO) == 0
                        ? invoice.getTotalAmount() : invoice.getTotalPaid());
                receipt.setBaseAmount(receipt.getAmount());
                receipt.setTaxAmount(BigDecimal.ZERO);
                receipt.setCurrency("USD");
                receipt.setStatus("ISSUED");
                receipt.setIssuedAt(invoice.getInvoiceDate());
                receipt.setFiscalDevice("FD-EDUPACK-01");
                receipt.setFiscalCode("FISC-" + String.format("%04d", i + 1));
                receipt.setNotes("Seeded fiscal receipt");
                fiscalReceiptRepository.save(receipt);
                i++;
            }
        }
        if (paymentGatewayTransactionRepository.count() == 0) {
            for (int i = 1; i <= 5; i++) {
                PaymentGatewayTransaction tx = new PaymentGatewayTransaction();
                tx.setReference("PGT-2026-" + String.format("%04d", i));
                tx.setProvider(i % 2 == 0 ? "ECOCASH" : "VISA");
                tx.setAmount(new BigDecimal(i % 2 == 0 ? "337.50" : "1550.00"));
                tx.setBaseAmount(tx.getAmount());
                tx.setCurrency("USD");
                tx.setStatus(i <= 3 ? "COMPLETED" : "PENDING");
                tx.setCustomerName("Student Account " + i);
                tx.setCustomerEmail("student" + i + "@student.edupack.local");
                tx.setDescription("Online student fee payment");
                tx.setTransactionDate(LocalDate.now().minusDays(i));
                tx.setGatewayReference("GW-" + (10000 + i));
                tx.setNotes("Seeded gateway transaction");
                paymentGatewayTransactionRepository.save(tx);
            }
        }
        if (paymentPlanRecordRepository.count() == 0 && !paymentPlanRepository.findAll().isEmpty()) {
            PaymentPlan plan = paymentPlanRepository.findAll().get(0);
            PaymentPlanRecord record = new PaymentPlanRecord();
            record.setPlanNumber(plan.getPlanNumber());
            record.setCustomerName(plan.getCustomerName());
            record.setTotalAmount(plan.getDebt());
            record.setInstallmentAmount(new BigDecimal("337.50"));
            record.setBaseAmount(plan.getDebt());
            record.setCurrency("USD");
            record.setStartDate(plan.getStartDate());
            record.setEndDate(plan.getEndDate());
            record.setStatus(plan.getPlanStatus());
            record.setNotes("Seeded finance operations payment plan");
            paymentPlanRecordRepository.save(record);
        }
        if (procurementRequisitionRecordRepository.count() == 0) {
            String[][] reqs = {
                    {"REQ-2026-201", "Laboratory consumables", "Science Department", "1850.00", "APPROVED"},
                    {"REQ-2026-202", "Office furniture", "Administration", "4200.00", "PENDING"},
                    {"REQ-2026-203", "Network switches", "ICT Services", "9600.00", "APPROVED"},
                    {"REQ-2026-204", "Vehicle tyres", "Fleet Management", "2400.00", "PENDING"}
            };
            int i = 0;
            for (String[] r : reqs) {
                ProcurementRequisitionRecord record = new ProcurementRequisitionRecord();
                record.setReference(r[0]);
                record.setTitle(r[1]);
                record.setDepartment(r[2]);
                record.setAmount(new BigDecimal(r[3]));
                record.setStatus(r[4]);
                record.setRequestDate(LocalDate.now().plusDays(i));
                record.setNotes("Seeded requisition record");
                procurementRequisitionRecordRepository.save(record);
                i++;
            }
        }
        if (procurementPurchaseOrderRecordRepository.count() == 0) {
            String[][] orders = {
                    {"PO-2026-301", "Office Suppliers Ltd", "2450.00", "APPROVED"},
                    {"PO-2026-302", "TechServe Systems", "9600.00", "ISSUED"},
                    {"PO-2026-303", "Fleet Parts Africa", "2400.00", "DRAFT"}
            };
            int i = 0;
            for (String[] o : orders) {
                ProcurementPurchaseOrderRecord record = new ProcurementPurchaseOrderRecord();
                record.setOrderNumber(o[0]);
                record.setSupplier(o[1]);
                record.setTotal(new BigDecimal(o[2]));
                record.setStatus(o[3]);
                record.setOrderDate(LocalDate.now().minusDays(8 - i * 2L));
                procurementPurchaseOrderRecordRepository.save(record);
                i++;
            }
        }
    }
}
