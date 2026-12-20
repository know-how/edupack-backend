package com.edupack.billing.services.serviceImpl;

import com.edupack.admission.Models.AdmissionAcademicYear;
import com.edupack.admission.Models.AdmissionProgram;
import com.edupack.admission.Models.AdmissionSession;
import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.admission.Repositories.AdmissionStudentRepository;
import com.edupack.billing.Model.StudentAccount;
import com.edupack.billing.services.commands.CreateInvoiceCommand;
import com.edupack.billing.services.commands.CreateInvoiceLineCommand;
import com.edupack.feesmanagement.Models.Discount;
import com.edupack.feesmanagement.Models.FeeItem;
import com.edupack.feesmanagement.Models.FeeStructure;
import com.edupack.feesmanagement.Models.FeeStructureItem;
import com.edupack.feesmanagement.Models.FeeWaiver;
import com.edupack.feesmanagement.Models.StudentDiscount;
import com.edupack.feesmanagement.Models.Enums.DiscountType;
import com.edupack.feesmanagement.Models.Enums.FeeCategory;
import com.edupack.feesmanagement.Models.Enums.FeeStructureStatus;
import com.edupack.feesmanagement.Models.Enums.StudentCategory;
import com.edupack.feesmanagement.Repositories.FeeStructureItemRepository;
import com.edupack.feesmanagement.Repositories.FeeStructureRepository;
import com.edupack.feesmanagement.Repositories.FeeWaiverRepository;
import com.edupack.feesmanagement.Repositories.StudentDiscountRepository;
import com.edupack.financialcore.Model.ChartOfAccount;
import com.edupack.financialcore.Model.LedgerAccount;
import com.edupack.financialcore.Repositories.LedgerAccountRepository;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Resolves the published Fee Structure applicable to a student account and
 * builds invoice lines from its fee structure items, applying approved student
 * discounts and fee waivers, and resolving each fee item's GL revenue account
 * to the fiscal year ledger account.
 */
@Service
@AllArgsConstructor
public class FeeBillingService {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private final AdmissionStudentRepository admissionStudentRepository;
    private final FeeStructureRepository feeStructureRepository;
    private final FeeStructureItemRepository feeStructureItemRepository;
    private final StudentDiscountRepository studentDiscountRepository;
    private final FeeWaiverRepository feeWaiverRepository;
    private final LedgerAccountRepository ledgerAccountRepository;

    @Transactional(readOnly = true)
    public PreparedInvoice prepare(StudentAccount account, Long fiscalYearId, LocalDate billingDate,
                                   Long programFilterId, Long academicYearFilterId) {
        LocalDate date = billingDate == null ? LocalDate.now() : billingDate;
        if (account == null) {
            return PreparedInvoice.skipped("Student account is required");
        }
        AdmissionStudent student = admissionStudentRepository.findById(account.getStudentId())
                .filter(s -> !s.isDeleted())
                .orElse(null);
        if (student == null) {
            return PreparedInvoice.skipped("Student record not found for account " + account.getAccountNumber());
        }
        AdmissionProgram admissionProgram = student.getProgram();
        Long admissionProgramId = admissionProgram == null ? null : admissionProgram.getId();
        Long curriculumProgramId = admissionProgram == null || admissionProgram.getProgram() == null
                ? null : admissionProgram.getProgram().getId();
        if (programFilterId != null
                && !Objects.equals(programFilterId, admissionProgramId)
                && !Objects.equals(programFilterId, curriculumProgramId)) {
            return PreparedInvoice.skipped("Student programme is outside this billing run");
        }
        AdmissionSession session = student.getSession();
        AdmissionAcademicYear academicYear = session == null ? null : session.getAcademicYear();
        Long studentYearId = academicYear == null ? null : academicYear.getId();
        if (academicYearFilterId != null && studentYearId != null && !Objects.equals(academicYearFilterId, studentYearId)) {
            return PreparedInvoice.skipped("Student academic year is outside this billing run");
        }
        Long structureYearId = studentYearId != null ? studentYearId : academicYearFilterId;
        if (curriculumProgramId == null) {
            return PreparedInvoice.skipped("Student has no linked curriculum programme");
        }
        if (structureYearId == null) {
            return PreparedInvoice.skipped("Student has no linked academic year");
        }
        String accountCurrency = account.getCurrency() == null ? "" : account.getCurrency().trim().toUpperCase();
        List<FeeStructure> activeStructures = feeStructureRepository
                .findByDeletedFalseAndStatusOrderByCreatedDateDesc(FeeStructureStatus.ACTIVE);
        Comparator<FeeStructure> newestFirst = Comparator
                .comparing((FeeStructure f) -> f.getStructureVersion() == null ? 0 : f.getStructureVersion())
                .thenComparing(f -> f.getEffectiveFrom() == null ? LocalDate.MIN : f.getEffectiveFrom())
                .reversed();
        List<FeeStructure> matching = activeStructures.stream()
                .filter(f -> f.getProgram() != null && Objects.equals(f.getProgram().getId(), curriculumProgramId))
                .filter(f -> f.getAdmissionAcademicYear() != null
                        && Objects.equals(f.getAdmissionAcademicYear().getId(), structureYearId))
                .filter(f -> activeOn(f, date))
                .filter(f -> currencyMatches(f, accountCurrency))
                .sorted(newestFirst)
                .toList();
        FeeStructure structure = matching.stream()
                .filter(f -> f.getStudentCategory() == null || f.getStudentCategory() == StudentCategory.LOCAL)
                .filter(f -> f.getYearOfStudy() == null || f.getYearOfStudy() == 1)
                .findFirst()
                .orElse(matching.isEmpty() ? null : matching.get(0));
        if (structure == null) {
            return PreparedInvoice.skipped("No ACTIVE fee structure for programme " + curriculumProgramId
                    + ", academic year " + structureYearId
                    + (accountCurrency.isBlank() ? "" : " and currency " + accountCurrency));
        }
        List<FeeStructureItem> items = feeStructureItemRepository
                .findByFeeStructure_IdAndDeletedFalseOrderBySortOrderAscIdAsc(structure.getId());
        if (items.isEmpty()) {
            return PreparedInvoice.skipped("Fee structure " + structure.getName() + " has no fee items");
        }

        List<CreateInvoiceLineCommand> lineCommands = new ArrayList<>();
        List<Map<String, Object>> summaries = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal totalDiscount = BigDecimal.ZERO;
        BigDecimal total = BigDecimal.ZERO;
        for (FeeStructureItem item : items) {
            FeeItem feeItem = item.getFeeItem();
            if (feeItem == null || Boolean.TRUE.equals(feeItem.isDeleted())) {
                continue;
            }
            BigDecimal gross = item.getAmount() == null ? BigDecimal.ZERO : item.getAmount();
            if (gross.signum() < 0) {
                continue;
            }
            BigDecimal discount = calculateDiscount(student, item, feeItem, gross, structureYearId, date);
            BigDecimal net = gross.subtract(discount);
            Long ledgerAccountId = resolveLedgerAccountId(feeItem, fiscalYearId);
            CreateInvoiceLineCommand command = new CreateInvoiceLineCommand();
            command.setFeeStructureItemId(item.getId());
            command.setFeeItemId(feeItem.getId());
            command.setLineType(mapLineType(feeItem.getCategory()));
            command.setDescription(feeItem.getName() + " — " + structure.getName());
            command.setQuantity(BigDecimal.ONE);
            command.setUnitAmount(gross);
            command.setDiscountAmount(discount);
            command.setGlRevenueAccountId(ledgerAccountId);
            command.setRefundable(Boolean.TRUE.equals(feeItem.getRefundable()));
            lineCommands.add(command);

            Map<String, Object> summary = new LinkedHashMap<>();
            summary.put("feeStructureItemId", item.getId());
            summary.put("feeItemId", feeItem.getId());
            summary.put("feeCode", feeItem.getFeeCode());
            summary.put("feeItem", feeItem.getName());
            summary.put("category", feeItem.getCategory() == null ? null : feeItem.getCategory().name());
            summary.put("description", command.getDescription());
            summary.put("lineType", command.getLineType());
            summary.put("quantity", BigDecimal.ONE);
            summary.put("unitAmount", gross);
            summary.put("discountAmount", discount);
            summary.put("lineAmount", net);
            summary.put("glRevenueAccountId", ledgerAccountId);
            summary.put("glAccountNumber", feeItem.getGlAccount() == null ? null : feeItem.getGlAccount().getAccountNumber());
            summary.put("glAccountName", feeItem.getGlAccount() == null ? null : feeItem.getGlAccount().getAccountName());
            summaries.add(summary);

            subtotal = subtotal.add(gross);
            totalDiscount = totalDiscount.add(discount);
            total = total.add(net);
        }
        if (lineCommands.isEmpty()) {
            return PreparedInvoice.skipped("Fee structure " + structure.getName() + " has no billable fee items");
        }
        String yearLabel = structure.getAdmissionAcademicYear() == null
                || structure.getAdmissionAcademicYear().getYear() == null
                ? null : String.valueOf(structure.getAdmissionAcademicYear().getYear().getYear());
        String currency = structure.getCurrency() == null ? account.getCurrency() : structure.getCurrency().getCode();
        return new PreparedInvoice(null, structure.getId(), structure.getName(), structure.getStructureVersion(),
                structure.getProgram() == null ? null : structure.getProgram().getName(),
                structure.getAdmissionAcademicYear() == null ? null : structure.getAdmissionAcademicYear().getId(),
                yearLabel, currency, lineCommands, summaries, subtotal, totalDiscount, total);
    }

    private BigDecimal calculateDiscount(AdmissionStudent student, FeeStructureItem item, FeeItem feeItem,
                                         BigDecimal gross, Long academicYearId, LocalDate date) {
        BigDecimal remaining = gross;
        List<StudentDiscount> assignments = studentDiscountRepository
                .findByStudent_IdAndDeletedFalseOrderByCreatedDateDesc(student.getId());
        for (StudentDiscount assignment : assignments) {
            if (remaining.signum() <= 0) break;
            if (assignment == null || !"APPROVED".equalsIgnoreCase(assignment.getStatus())) continue;
            Discount discount = assignment.getDiscount();
            if (discount == null || discount.isDeleted() || !discount.isActive()) continue;
            if (assignment.getAcademicYear() != null && academicYearId != null
                    && !Objects.equals(assignment.getAcademicYear().getId(), academicYearId)) continue;
            if (discount.getValidFrom() != null && date.isBefore(discount.getValidFrom())) continue;
            if (discount.getValidTo() != null && date.isAfter(discount.getValidTo())) continue;
            if (discount.getFeeItems() != null && !discount.getFeeItems().isEmpty()
                    && discount.getFeeItems().stream().noneMatch(fi -> fi != null
                    && Objects.equals(fi.getId(), feeItem.getId()))) continue;
            BigDecimal value = discount.getValue();
            if (value == null || value.signum() <= 0) continue;
            BigDecimal amount = discount.getDiscountType() == DiscountType.PERCENTAGE
                    ? gross.multiply(value).divide(HUNDRED, 2, RoundingMode.HALF_UP)
                    : value;
            if (amount.signum() <= 0) continue;
            if (amount.compareTo(remaining) > 0) amount = remaining;
            remaining = remaining.subtract(amount);
        }
        List<FeeWaiver> waivers = feeWaiverRepository
                .findByStudent_IdAndDeletedFalseOrderByCreatedDateDesc(student.getId());
        for (FeeWaiver waiver : waivers) {
            if (remaining.signum() <= 0) break;
            if (waiver == null || !"APPROVED".equalsIgnoreCase(waiver.getStatus())) continue;
            if (waiver.getFeeStructureItem() == null
                    || !Objects.equals(waiver.getFeeStructureItem().getId(), item.getId())) continue;
            BigDecimal amount = waiver.getAmount();
            if (amount == null || amount.signum() <= 0) continue;
            if (amount.compareTo(remaining) > 0) amount = remaining;
            remaining = remaining.subtract(amount);
        }
        return gross.subtract(remaining).max(BigDecimal.ZERO);
    }

    private Long resolveLedgerAccountId(FeeItem feeItem, Long fiscalYearId) {
        ChartOfAccount coa = feeItem.getGlAccount();
        if (coa == null || coa.getAccountNumber() == null || fiscalYearId == null) {
            return null;
        }
        Optional<LedgerAccount> ledger = ledgerAccountRepository
                .findByAccountNumberAndFiscalYearId(coa.getAccountNumber(), fiscalYearId);
        return ledger.map(LedgerAccount::getId).orElse(null);
    }

    private boolean activeOn(FeeStructure structure, LocalDate date) {
        if (structure.getEffectiveFrom() != null && date.isBefore(structure.getEffectiveFrom())) return false;
        return structure.getEffectiveTo() == null || !date.isAfter(structure.getEffectiveTo());
    }

    private boolean currencyMatches(FeeStructure structure, String accountCurrency) {
        if (accountCurrency == null || accountCurrency.isBlank()) return true;
        if (structure.getCurrency() == null || structure.getCurrency().getCode() == null) return true;
        return accountCurrency.equalsIgnoreCase(structure.getCurrency().getCode().trim());
    }

    private String mapLineType(FeeCategory category) {
        if (category == null) return "OTHER";
        return switch (category) {
            case TUITION -> "TUITION";
            case ACCOMMODATION -> "HOSTEL";
            case LEVY -> "REGISTRATION";
            default -> "OTHER";
        };
    }

    @Getter
    public static class PreparedInvoice {
        private final String skipReason;
        private final Long feeStructureId;
        private final String feeStructureName;
        private final Integer feeStructureVersion;
        private final String programName;
        private final Long academicYearId;
        private final String academicYearName;
        private final String currency;
        private final List<CreateInvoiceLineCommand> lines;
        private final List<Map<String, Object>> lineSummaries;
        private final BigDecimal subtotal;
        private final BigDecimal discountTotal;
        private final BigDecimal total;

        public PreparedInvoice(String skipReason, Long feeStructureId, String feeStructureName,
                               Integer feeStructureVersion, String programName, Long academicYearId,
                               String academicYearName, String currency,
                               List<CreateInvoiceLineCommand> lines, List<Map<String, Object>> lineSummaries,
                               BigDecimal subtotal, BigDecimal discountTotal, BigDecimal total) {
            this.skipReason = skipReason;
            this.feeStructureId = feeStructureId;
            this.feeStructureName = feeStructureName;
            this.feeStructureVersion = feeStructureVersion;
            this.programName = programName;
            this.academicYearId = academicYearId;
            this.academicYearName = academicYearName;
            this.currency = currency;
            this.lines = lines;
            this.lineSummaries = lineSummaries;
            this.subtotal = subtotal;
            this.discountTotal = discountTotal;
            this.total = total;
        }

        public static PreparedInvoice skipped(String reason) {
            return new PreparedInvoice(reason, null, null, null, null, null, null, null,
                    List.of(), List.of(), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
        }

        public boolean isBillable() {
            return skipReason == null && feeStructureId != null && lines != null && !lines.isEmpty()
                    && total != null && total.signum() > 0;
        }

        public CreateInvoiceCommand toCommand(Long studentAccountId, Long fiscalYearId, Long billingRunId,
                                              LocalDate invoiceDate, LocalDate dueDate, Long issuedBy) {
            CreateInvoiceCommand command = new CreateInvoiceCommand();
            command.setStudentAccountId(studentAccountId);
            command.setBillingRunId(billingRunId);
            command.setFeeStructureId(feeStructureId);
            command.setFiscalYearId(fiscalYearId);
            command.setInvoiceDate(invoiceDate);
            command.setDueDate(dueDate);
            if (currency != null) command.setCurrency(currency);
            command.setIssuedBy(issuedBy);
            command.setLines(lines);
            return command;
        }
    }
}
