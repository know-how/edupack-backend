package com.edupack.financialcore.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.financialcore.Model.CostCenter;
import com.edupack.financialcore.Model.FiscalYear;
import com.edupack.financialcore.Model.VoteLedger;
import com.edupack.financialcore.Model.VoteLine;
import com.edupack.financialcore.Repositories.ChartOfAccountRepository;
import com.edupack.financialcore.Repositories.CostCenterRepository;
import com.edupack.financialcore.Repositories.FiscalYearRepository;
import com.edupack.financialcore.Repositories.VoteLedgerRepository;
import com.edupack.financialcore.Repositories.VoteLineRepository;
import com.edupack.financialcore.services.VoteLineService;
import com.edupack.financialcore.services.commands.PostVoteLedgerCommand;
import com.edupack.financialcore.services.commands.SaveVoteLineCommand;
import com.edupack.financialcore.services.dto.DepartmentBudgetView;
import com.edupack.financialcore.services.dto.VoteLineView;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class VoteLineServiceImpl implements VoteLineService {

    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_INACTIVE = "INACTIVE";
    public static final String LEDGER_PENDING = "PENDING";
    public static final String LEDGER_POSTED = "POSTED";
    public static final String LEDGER_REVERSED = "REVERSED";

    private final VoteLineRepository voteLineRepository;
    private final VoteLedgerRepository voteLedgerRepository;
    private final CostCenterRepository costCenterRepository;
    private final ChartOfAccountRepository chartOfAccountRepository;
    private final FiscalYearRepository fiscalYearRepository;
    private final JdbcTemplate jdbcTemplate;

    @Override
    @Transactional(readOnly = true)
    public List<VoteLineView> list(boolean activeOnly, String search, Long costCenterId, Long fiscalYearId) {
        List<VoteLine> lines = activeOnly
                ? voteLineRepository.findByDeletedFalseAndActiveTrueOrderByVoteCodeAsc()
                : voteLineRepository.findByDeletedFalseOrderByVoteCodeAsc();
        Map<Long, CostCenter> costCenters = new HashMap<>();
        costCenterRepository.findAll().forEach(center -> costCenters.put(center.getId(), center));
        String needle = StringUtils.hasText(search) ? search.trim().toLowerCase(Locale.ROOT) : null;

        List<VoteLineView> views = new ArrayList<>();
        for (VoteLine line : lines) {
            if (costCenterId != null && !costCenterId.equals(line.getCostCenterId())) {
                continue;
            }
            if (fiscalYearId != null && !fiscalYearId.equals(line.getFiscalYearId())) {
                continue;
            }
            if (needle != null) {
                String haystack = ((line.getVoteCode() == null ? "" : line.getVoteCode()) + " "
                        + (line.getDescription() == null ? "" : line.getDescription()) + " "
                        + (line.getProgramme() == null ? "" : line.getProgramme())).toLowerCase(Locale.ROOT);
                if (!haystack.contains(needle)) {
                    continue;
                }
            }
            CostCenter center = line.getCostCenterId() == null ? null : costCenters.get(line.getCostCenterId());
            views.add(toView(line, center));
        }
        return views;
    }

    @Override
    @Transactional(readOnly = true)
    public VoteLineView getView(Long id) {
        VoteLine line = requireEntity(id);
        CostCenter center = line.getCostCenterId() == null ? null
                : costCenterRepository.findById(line.getCostCenterId()).orElse(null);
        return toView(line, center);
    }

    @Override
    @Transactional(readOnly = true)
    public VoteLine requireEntity(Long id) {
        if (id == null) {
            throw new InvalidRequestException("Vote line id is required");
        }
        return voteLineRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new RecordNotFoundException("Vote line not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public VoteLine requireActiveByCode(String voteCode) {
        if (!StringUtils.hasText(voteCode)) {
            throw new InvalidRequestException("Vote code is required");
        }
        VoteLine line = voteLineRepository.findByVoteCodeIgnoreCaseAndDeletedFalse(voteCode.trim())
                .orElseThrow(() -> new RecordNotFoundException(
                        "Vote line not found in the financial module: " + voteCode.trim()));
        if (!isUsable(line)) {
            throw new InvalidRequestException("Vote line " + line.getVoteCode() + " is not active");
        }
        return line;
    }

    @Override
    public VoteLineView create(SaveVoteLineCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Vote line payload is required");
        }
        String voteCode = requireText(command.voteCode(), "Vote code");
        String description = requireText(command.description(), "Vote description");
        if (voteLineRepository.existsByVoteCodeIgnoreCaseAndDeletedFalse(voteCode)) {
            throw new InvalidRequestException("A vote line with code " + voteCode + " already exists");
        }
        validateReferences(command);

        VoteLine line = new VoteLine();
        apply(line, command, voteCode, description);
        line.setActive(true);
        line.setDeleted(false);
        line = voteLineRepository.save(line);
        return toView(line, resolveCostCenter(line));
    }

    @Override
    public VoteLineView update(Long id, SaveVoteLineCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Vote line payload is required");
        }
        VoteLine line = requireEntity(id);
        String voteCode = requireText(command.voteCode(), "Vote code");
        String description = requireText(command.description(), "Vote description");
        voteLineRepository.findByVoteCodeIgnoreCaseAndDeletedFalse(voteCode)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new InvalidRequestException("A vote line with code " + voteCode + " already exists");
                });
        validateReferences(command);

        apply(line, command, voteCode, description);
        line = voteLineRepository.save(line);
        return toView(line, resolveCostCenter(line));
    }

    @Override
    public void delete(Long id) {
        VoteLine line = requireEntity(id);
        line.setDeleted(true);
        line.setActive(false);
        voteLineRepository.save(line);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VoteLedger> ledger(Long voteLineId) {
        requireEntity(voteLineId);
        return voteLedgerRepository.findByVoteLineIdAndDeletedFalseOrderByIdDesc(voteLineId);
    }

    @Override
    public VoteLedger postEntry(Long voteLineId, PostVoteLedgerCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Vote ledger payload is required");
        }
        VoteLine line = requireEntity(voteLineId);
        BigDecimal debit = nonNull(command.debit());
        BigDecimal credit = nonNull(command.credit());
        if (debit.signum() < 0 || credit.signum() < 0) {
            throw new InvalidRequestException("Ledger amounts cannot be negative");
        }
        boolean hasDebit = debit.signum() > 0;
        boolean hasCredit = credit.signum() > 0;
        if (hasDebit == hasCredit) {
            throw new InvalidRequestException("Provide exactly one of debit or credit with a positive amount");
        }
        if (hasDebit && availableBalance(line.getId()).compareTo(debit) < 0) {
            throw new InvalidRequestException("Insufficient balance on vote line " + line.getVoteCode()
                    + ": available " + availableBalance(line.getId()).toPlainString()
                    + ", required " + debit.toPlainString());
        }
        String source = StringUtils.hasText(command.source()) ? command.source().trim().toUpperCase(Locale.ROOT) : "MANUAL";
        String externalDoc = StringUtils.hasText(command.externalDoc()) ? command.externalDoc().trim() : null;
        String status = StringUtils.hasText(command.status())
                ? command.status().trim().toUpperCase(Locale.ROOT)
                : LEDGER_POSTED;
        if (!List.of(LEDGER_PENDING, LEDGER_POSTED, LEDGER_REVERSED).contains(status)) {
            throw new InvalidRequestException("Unsupported ledger status: " + command.status());
        }
        LocalDate date = command.transactionDate() == null ? LocalDate.now() : command.transactionDate();
        if (hasDebit) {
            return recordEntry(line, debit, BigDecimal.ZERO, source, externalDoc, status,
                    trimToNull(command.description()), date);
        }
        return recordEntry(line, BigDecimal.ZERO, credit, source, externalDoc, status,
                trimToNull(command.description()), date);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal availableBalance(Long voteLineId) {
        VoteLine line = requireEntity(voteLineId);
        return computeBalance(line).available();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentBudgetView> departmentBudgets(Long fiscalYearId) {
        Map<Long, CostCenter> costCenters = new HashMap<>();
        costCenterRepository.findAll().forEach(center -> costCenters.put(center.getId(), center));

        Map<Long, DepartmentInfo> departments = new LinkedHashMap<>();
        jdbcTemplate.query("""
                select id, code, name
                from public.human_resource_department
                where coalesce(deleted, false) = false
                order by name
                """, rs -> {
            Long id = rs.getLong("id");
            departments.put(id, new DepartmentInfo(id, rs.getString("code"), rs.getString("name")));
        });

        String targetYearName = null;
        if (fiscalYearId != null) {
            targetYearName = fiscalYearRepository.findByIdAndDeletedFalse(fiscalYearId)
                    .map(FiscalYear::getYearName).orElse(null);
        }

        Map<String, DepartmentAccumulator> aggregates = new LinkedHashMap<>();
        if (fiscalYearId != null) {
            for (DepartmentInfo department : departments.values()) {
                String key = department.id + "-" + fiscalYearId;
                aggregates.put(key, new DepartmentAccumulator(department, fiscalYearId, targetYearName));
            }
        }

        for (VoteLine line : voteLineRepository.findByDeletedFalseOrderByVoteCodeAsc()) {
            if (fiscalYearId != null && !fiscalYearId.equals(line.getFiscalYearId())) {
                continue;
            }
            CostCenter center = line.getCostCenterId() == null ? null : costCenters.get(line.getCostCenterId());
            if (center == null || center.getDepartmentId() == null) {
                continue;
            }
            DepartmentInfo department = departments.get(center.getDepartmentId());
            if (department == null) {
                continue;
            }
            Long lineYearId = line.getFiscalYearId();
            Long aggregateYearId = fiscalYearId != null ? fiscalYearId : lineYearId;
            String yearName = fiscalYearId != null ? targetYearName : fiscalYearName(lineYearId);
            String key = department.id + "-" + (aggregateYearId == null ? 0 : aggregateYearId);
            DepartmentAccumulator accumulator = aggregates.computeIfAbsent(key,
                    ignored -> new DepartmentAccumulator(department, aggregateYearId, yearName));
            Balance balance = computeBalance(line);
            accumulator.include(line, center, balance);
        }

        return aggregates.values().stream()
                .map(DepartmentAccumulator::toView)
                .sorted(Comparator.comparing(DepartmentBudgetView::departmentName,
                                Comparator.nullsLast(String::compareToIgnoreCase))
                        .thenComparing(view -> view.fiscalYearName() == null ? "" : view.fiscalYearName()))
                .toList();
    }

    @Override
    public VoteLedger recordDebit(VoteLine voteLine, BigDecimal amount, String source, String externalDoc,
                                  String status, String description, LocalDate transactionDate) {
        BigDecimal value = nonNull(amount);
        if (value.signum() <= 0) {
            return null;
        }
        return recordEntry(voteLine, value, BigDecimal.ZERO, source, externalDoc, normalizeLedgerStatus(status),
                trimToNull(description), transactionDate == null ? LocalDate.now() : transactionDate);
    }

    @Override
    public VoteLedger recordCredit(VoteLine voteLine, BigDecimal amount, String source, String externalDoc,
                                   String status, String description, LocalDate transactionDate) {
        BigDecimal value = nonNull(amount);
        if (value.signum() <= 0) {
            return null;
        }
        return recordEntry(voteLine, BigDecimal.ZERO, value, source, externalDoc, normalizeLedgerStatus(status),
                trimToNull(description), transactionDate == null ? LocalDate.now() : transactionDate);
    }

    @Override
    public void markPosted(String source, String externalDoc) {
        if (!StringUtils.hasText(source) || !StringUtils.hasText(externalDoc)) {
            return;
        }
        List<VoteLedger> entries = voteLedgerRepository
                .findBySourceIgnoreCaseAndExternalDocAndDeletedFalseOrderByIdAsc(source.trim(), externalDoc.trim());
        for (VoteLedger entry : entries) {
            if (LEDGER_PENDING.equalsIgnoreCase(entry.getStatus())) {
                entry.setStatus(LEDGER_POSTED);
                voteLedgerRepository.save(entry);
            }
        }
    }

    @Override
    public void reverseEntries(String source, String externalDoc) {
        if (!StringUtils.hasText(source) || !StringUtils.hasText(externalDoc)) {
            return;
        }
        List<VoteLedger> entries = voteLedgerRepository
                .findBySourceIgnoreCaseAndExternalDocAndDeletedFalseOrderByIdAsc(source.trim(), externalDoc.trim());
        for (VoteLedger entry : entries) {
            if (!LEDGER_REVERSED.equalsIgnoreCase(entry.getStatus())) {
                entry.setStatus(LEDGER_REVERSED);
                voteLedgerRepository.save(entry);
            }
        }
    }

    private void apply(VoteLine line, SaveVoteLineCommand command, String voteCode, String description) {
        line.setVoteCode(voteCode);
        line.setDescription(description);
        line.setCostCenterId(command.costCenterId());
        line.setFiscalYearId(command.fiscalYearId());
        line.setAccountNumber(trimToNull(command.accountNumber()) == null ? null
                : command.accountNumber().trim().toUpperCase(Locale.ROOT));
        line.setChartVoteCode(trimToNull(command.chartVoteCode()));
        line.setProgramme(trimToNull(command.programme()));
        line.setSubProgramme(trimToNull(command.subProgramme()));
        line.setCategory(trimToNull(command.category()));
        line.setSubCategory(trimToNull(command.subCategory()));
        BigDecimal budget = nonNull(command.budgetAmount());
        if (budget.signum() < 0) {
            throw new InvalidRequestException("Vote line budget cannot be negative");
        }
        line.setBudgetAmount(budget);
        String status = StringUtils.hasText(command.status())
                ? command.status().trim().toUpperCase(Locale.ROOT) : STATUS_ACTIVE;
        if (!List.of(STATUS_ACTIVE, STATUS_INACTIVE).contains(status)) {
            throw new InvalidRequestException("Vote line status must be ACTIVE or INACTIVE");
        }
        line.setStatus(status);
        line.setActive(STATUS_ACTIVE.equals(status));
        line.setNotes(trimToNull(command.notes()));
    }

    private void validateReferences(SaveVoteLineCommand command) {
        if (command.costCenterId() == null) {
            throw new InvalidRequestException("Cost centre is required for a vote line");
        }
        if (costCenterRepository.findByIdAndDeletedFalse(command.costCenterId()).isEmpty()) {
            throw new RecordNotFoundException("Cost centre not found: " + command.costCenterId());
        }
        if (command.fiscalYearId() == null) {
            throw new InvalidRequestException("Fiscal year is required for a vote line");
        }
        if (fiscalYearRepository.findByIdAndDeletedFalse(command.fiscalYearId()).isEmpty()) {
            throw new RecordNotFoundException("Fiscal year not found: " + command.fiscalYearId());
        }
        if (StringUtils.hasText(command.accountNumber())
                && chartOfAccountRepository.findByAccountNumberIgnoreCaseAndDeletedFalse(
                        command.accountNumber().trim()).isEmpty()) {
            throw new RecordNotFoundException("Chart of account not found: " + command.accountNumber());
        }
    }

    private VoteLedger recordEntry(VoteLine line, BigDecimal debit, BigDecimal credit, String source,
                                   String externalDoc, String status, String description, LocalDate date) {
        VoteLedger entry = new VoteLedger();
        entry.setVoteLine(line);
        entry.setDebit(debit);
        entry.setCredit(credit);
        entry.setSource(StringUtils.hasText(source) ? source.trim() : null);
        entry.setExternalDoc(StringUtils.hasText(externalDoc) ? externalDoc.trim() : null);
        entry.setStatus(status);
        entry.setDescription(description);
        entry.setTransactionDate(date);
        entry.setActive(true);
        entry.setDeleted(false);
        return voteLedgerRepository.save(entry);
    }

    private String normalizeLedgerStatus(String status) {
        if (!StringUtils.hasText(status)) {
            return LEDGER_PENDING;
        }
        String normalized = status.trim().toUpperCase(Locale.ROOT);
        return List.of(LEDGER_PENDING, LEDGER_POSTED, LEDGER_REVERSED).contains(normalized)
                ? normalized : LEDGER_PENDING;
    }

    private VoteLineView toView(VoteLine line, CostCenter center) {
        Balance balance = computeBalance(line);
        Long departmentId = center == null ? null : center.getDepartmentId();
        return new VoteLineView(
                line.getId(),
                line.getVoteCode(),
                line.getDescription(),
                line.getCostCenterId(),
                center == null ? null : center.getCode(),
                center == null ? null : center.getName(),
                departmentId,
                departmentName(departmentId),
                line.getFiscalYearId(),
                fiscalYearName(line.getFiscalYearId()),
                line.getAccountNumber(),
                line.getChartVoteCode(),
                line.getProgramme(),
                line.getSubProgramme(),
                line.getCategory(),
                line.getSubCategory(),
                nonNull(line.getBudgetAmount()),
                balance.credits(),
                balance.debits(),
                balance.pendingDebit(),
                balance.postedDebit(),
                balance.available(),
                line.getStatus(),
                line.getNotes(),
                line.isActive(),
                line.isDeleted());
    }

    private String fiscalYearName(Long fiscalYearId) {
        if (fiscalYearId == null) {
            return null;
        }
        return fiscalYearRepository.findById(fiscalYearId)
                .map(FiscalYear::getYearName)
                .orElse(null);
    }

    private String departmentName(Long departmentId) {
        if (departmentId == null) {
            return null;
        }
        try {
            return jdbcTemplate.query(
                    "select name from public.human_resource_department where id = ? and coalesce(deleted, false) = false",
                    rs -> rs.next() ? rs.getString(1) : null,
                    departmentId);
        } catch (Exception ex) {
            return null;
        }
    }

    private record DepartmentInfo(Long id, String code, String name) {
    }

    private static final class DepartmentAccumulator {
        private final DepartmentInfo department;
        private final Long fiscalYearId;
        private final String fiscalYearName;
        private final Set<Long> costCenterIds = new HashSet<>();
        private long voteLineCount = 0;
        private BigDecimal budgeted = BigDecimal.ZERO;
        private BigDecimal committed = BigDecimal.ZERO;
        private BigDecimal actual = BigDecimal.ZERO;
        private BigDecimal available = BigDecimal.ZERO;

        private DepartmentAccumulator(DepartmentInfo department, Long fiscalYearId, String fiscalYearName) {
            this.department = department;
            this.fiscalYearId = fiscalYearId;
            this.fiscalYearName = fiscalYearName;
        }

        private void include(VoteLine line, CostCenter center, Balance balance) {
            if (center.getId() != null) {
                costCenterIds.add(center.getId());
            }
            voteLineCount++;
            budgeted = budgeted.add(line.getBudgetAmount() == null ? BigDecimal.ZERO : line.getBudgetAmount());
            committed = committed.add(balance.pendingDebit());
            actual = actual.add(balance.postedDebit());
            available = available.add(balance.available());
        }

        private DepartmentBudgetView toView() {
            return new DepartmentBudgetView(
                    department.id(),
                    department.code(),
                    department.name(),
                    fiscalYearId,
                    fiscalYearName,
                    costCenterIds.size(),
                    voteLineCount,
                    budgeted,
                    committed,
                    actual,
                    available);
        }
    }

    private Balance computeBalance(VoteLine line) {
        BigDecimal credits = nonNull(line.getBudgetAmount());
        BigDecimal debits = BigDecimal.ZERO;
        BigDecimal pending = BigDecimal.ZERO;
        BigDecimal posted = BigDecimal.ZERO;
        for (VoteLedger entry : voteLedgerRepository.findByVoteLineIdAndDeletedFalseOrderByIdDesc(line.getId())) {
            if (LEDGER_REVERSED.equalsIgnoreCase(entry.getStatus())) {
                continue;
            }
            credits = credits.add(nonNull(entry.getCredit()));
            debits = debits.add(nonNull(entry.getDebit()));
            if (LEDGER_PENDING.equalsIgnoreCase(entry.getStatus())) {
                pending = pending.add(nonNull(entry.getDebit()));
            } else if (LEDGER_POSTED.equalsIgnoreCase(entry.getStatus())) {
                posted = posted.add(nonNull(entry.getDebit()));
            }
        }
        return new Balance(credits, debits, pending, posted, credits.subtract(debits));
    }

    private CostCenter resolveCostCenter(VoteLine line) {
        if (line.getCostCenterId() == null) {
            return null;
        }
        return costCenterRepository.findById(line.getCostCenterId()).orElse(null);
    }

    private boolean isUsable(VoteLine line) {
        return line != null && !line.isDeleted() && line.isActive()
                && (line.getStatus() == null || STATUS_ACTIVE.equalsIgnoreCase(line.getStatus()));
    }

    private String requireText(String value, String field) {
        if (!StringUtils.hasText(value)) {
            throw new InvalidRequestException(field + " is required");
        }
        return value.trim();
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private BigDecimal nonNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private record Balance(BigDecimal credits, BigDecimal debits, BigDecimal pendingDebit,
                           BigDecimal postedDebit, BigDecimal available) {
    }
}
