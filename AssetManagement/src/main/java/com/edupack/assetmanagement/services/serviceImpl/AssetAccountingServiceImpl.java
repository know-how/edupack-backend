package com.edupack.assetmanagement.services.serviceImpl;

import com.edupack.assetmanagement.Model.Asset;
import com.edupack.assetmanagement.Model.AssetBookTransaction;
import com.edupack.assetmanagement.Model.AssetDisposal;
import com.edupack.assetmanagement.Model.AssetImpairment;
import com.edupack.assetmanagement.Model.AssetMaintenance;
import com.edupack.assetmanagement.Model.AssetPostingProfile;
import com.edupack.assetmanagement.Model.AssetTransfer;
import com.edupack.assetmanagement.Repositories.AssetBookTransactionRepository;
import com.edupack.assetmanagement.Repositories.AssetPostingProfileRepository;
import com.edupack.assetmanagement.Repositories.AssetRepository;
import com.edupack.assetmanagement.services.AssetAccountingService;
import com.edupack.assetmanagement.services.commands.AssetPostingProfileCommand;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.financialcore.Model.FinanceBudget;
import com.edupack.financialcore.Model.FiscalYear;
import com.edupack.financialcore.Model.JournalEntry;
import com.edupack.financialcore.Model.LedgerAccount;
import com.edupack.financialcore.Repositories.FinanceBudgetRepository;
import com.edupack.financialcore.Repositories.FiscalYearRepository;
import com.edupack.financialcore.Repositories.LedgerAccountRepository;
import com.edupack.financialcore.services.PostingService;
import com.edupack.financialcore.services.commands.PostJournalCommand;
import com.edupack.financialcore.services.commands.PostJournalLine;
import com.edupack.parameters.campus.Models.Campus;
import com.edupack.parameters.campus.Repositories.CampusRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class AssetAccountingServiceImpl implements AssetAccountingService {

    public static final String EVENT_ACQUISITION = "ACQUISITION";
    public static final String EVENT_MAINTENANCE_EXPENSE = "MAINTENANCE_EXPENSE";
    public static final String EVENT_MAINTENANCE_CAPITALIZED = "MAINTENANCE_CAPITALIZED";
    public static final String EVENT_DEPRECIATION = "DEPRECIATION";
    public static final String EVENT_IMPAIRMENT = "IMPAIRMENT";
    public static final String EVENT_TRANSFER = "TRANSFER";
    public static final String EVENT_COMMISSIONING = "COMMISSIONING";
    public static final String EVENT_DISPOSAL = "DISPOSAL";

    private static final String STATUS_OPEN = "OPEN";
    private static final String STATUS_ACTIVE = "ACTIVE";
    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP);

    private final AssetPostingProfileRepository profileRepository;
    private final AssetBookTransactionRepository transactionRepository;
    private final AssetRepository assetRepository;
    private final PostingService postingService;
    private final LedgerAccountRepository ledgerAccountRepository;
    private final FiscalYearRepository fiscalYearRepository;
    private final FinanceBudgetRepository budgetRepository;
    private final CampusRepository campusRepository;
    private final JdbcTemplate jdbcTemplate;

    @Override
    @Transactional(readOnly = true)
    public AssetPostingProfile resolveProfile(Asset asset) {
        if (asset != null && asset.getClassification() != null && asset.getClassification().getId() != null) {
            AssetPostingProfile byClassification = profileRepository
                    .findFirstByClassificationIdAndDeletedFalse(asset.getClassification().getId())
                    .orElse(null);
            if (byClassification != null) {
                return byClassification;
            }
        }
        return profileRepository.findFirstByClassificationIdIsNullAndDeletedFalse()
                .orElseThrow(() -> new InvalidRequestException(
                        "No default asset posting profile is configured. Seed or create one in Asset Management."));
    }

    @Override
    @Transactional(readOnly = true)
    public Long resolveFiscalYearId(LocalDate eventDate, Long requestedFiscalYearId) {
        if (requestedFiscalYearId != null) {
            FiscalYear year = fiscalYearRepository.findByIdAndDeletedFalse(requestedFiscalYearId)
                    .orElseThrow(() -> new RecordNotFoundException("Fiscal year not found: " + requestedFiscalYearId));
            return year.getId();
        }
        List<FiscalYear> openYears = fiscalYearRepository.findByStatusAndDeletedFalse(STATUS_OPEN);
        if (openYears.isEmpty()) {
            throw new InvalidRequestException("No OPEN fiscal year exists; open a fiscal year before posting asset transactions");
        }
        LocalDate date = eventDate == null ? LocalDate.now() : eventDate;
        for (FiscalYear year : openYears) {
            if (year.getStartDate() != null && year.getEndDate() != null
                    && !date.isBefore(year.getStartDate()) && !date.isAfter(year.getEndDate())) {
                return year.getId();
            }
        }
        return openYears.get(0).getId();
    }

    @Override
    public AssetBookTransaction postAcquisition(Asset asset,
                                                BigDecimal amount,
                                                LocalDate acquisitionDate,
                                                Long budgetId,
                                                String creditAccountNumber,
                                                Long fiscalYearId,
                                                String reference) {
        BigDecimal value = money(amount);
        if (value.signum() <= 0) {
            return null;
        }
        Long fyId = resolveFiscalYearId(acquisitionDate, fiscalYearId);
        AssetPostingProfile profile = resolveProfile(asset);
        Long campusId = campusId(asset);
        Long costCenterId = costCenterId(asset);
        String creditAccount = accountOr(creditAccountNumber, profile.getPayableAccountNumber());
        String debitAccount = Boolean.TRUE.equals(asset.getConstructionInProgress())
                ? profile.getCipAccountNumber() : profile.getAssetAccountNumber();
        if (budgetId != null) {
            consumeBudget(budgetId, fyId, costCenterId, debitAccount, value,
                    "Asset acquisition " + asset.getAssetNumber());
        }
        LocalDate date = acquisitionDate == null ? LocalDate.now() : acquisitionDate;
        String narration = (Boolean.TRUE.equals(asset.getConstructionInProgress())
                ? "Construction-in-progress cost for " : "Capitalisation of asset ")
                + asset.getAssetNumber() + " - " + asset.getAssetName();
        List<PostJournalLine> lines = List.of(
                line(fyId, debitAccount, campusId, costCenterId, value, ZERO, narration),
                line(fyId, creditAccount, campusId, costCenterId, ZERO, value, narration)
        );
        return recordAndPost(asset, EVENT_ACQUISITION, date, value, fyId, campusId, costCenterId,
                reference, narration, lines);
    }

    @Override
    public AssetBookTransaction postMaintenance(Asset asset,
                                                AssetMaintenance maintenance,
                                                boolean capitalize,
                                                Long budgetId,
                                                String creditAccountNumber,
                                                Long fiscalYearId) {
        BigDecimal cost = money(maintenance.getCost());
        if (cost.signum() <= 0) {
            return null;
        }
        LocalDate date = maintenance.getDateMaintained() == null ? LocalDate.now() : maintenance.getDateMaintained();
        Long fyId = resolveFiscalYearId(date, fiscalYearId);
        AssetPostingProfile profile = resolveProfile(asset);
        Long campusId = campusId(asset);
        Long costCenterId = costCenterId(asset);
        String debitAccount = capitalize
                ? (Boolean.TRUE.equals(asset.getConstructionInProgress())
                    ? profile.getCipAccountNumber() : profile.getAssetAccountNumber())
                : profile.getMaintenanceExpenseAccountNumber();
        String creditAccount = accountOr(creditAccountNumber, profile.getPayableAccountNumber());
        if (budgetId != null) {
            consumeBudget(budgetId, fyId, costCenterId, debitAccount, cost,
                    "Asset maintenance " + asset.getAssetNumber());
        }
        String eventType = capitalize ? EVENT_MAINTENANCE_CAPITALIZED : EVENT_MAINTENANCE_EXPENSE;
        String narration = (capitalize ? "Capitalised maintenance" : "Maintenance expense")
                + " for asset " + asset.getAssetNumber()
                + (StringUtils.hasText(maintenance.getType()) ? " - " + maintenance.getType() : "");
        List<PostJournalLine> lines = List.of(
                line(fyId, debitAccount, campusId, costCenterId, cost, ZERO, narration),
                line(fyId, creditAccount, campusId, costCenterId, ZERO, cost, narration)
        );
        return recordAndPost(asset, eventType, date, cost, fyId, campusId, costCenterId,
                maintenance.getId() == null ? null : "MAINT-" + maintenance.getId(), narration, lines);
    }

    @Override
    public AssetBookTransaction postImpairment(Asset asset,
                                               AssetImpairment impairment,
                                               Long fiscalYearId) {
        BigDecimal amount = money(impairment.getAmount());
        if (amount.signum() <= 0) {
            return null;
        }
        LocalDate date = impairment.getImpairmentDate() == null ? LocalDate.now() : impairment.getImpairmentDate();
        Long fyId = resolveFiscalYearId(date, fiscalYearId);
        AssetPostingProfile profile = resolveProfile(asset);
        Long campusId = campusId(asset);
        Long costCenterId = costCenterId(asset);
        String narration = "Impairment of asset " + asset.getAssetNumber()
                + (StringUtils.hasText(impairment.getReason()) ? " - " + impairment.getReason() : "");
        List<PostJournalLine> lines = List.of(
                line(fyId, profile.getImpairmentLossAccountNumber(), campusId, costCenterId, amount, ZERO, narration),
                line(fyId, profile.getAccumulatedImpairmentAccountNumber(), campusId, costCenterId, ZERO, amount, narration)
        );
        return recordAndPost(asset, EVENT_IMPAIRMENT, date, amount, fyId, campusId, costCenterId,
                impairment.getId() == null ? null : "IMP-" + impairment.getId(), narration, lines);
    }

    @Override
    public AssetBookTransaction postCommissioning(Asset asset,
                                                  LocalDate commissionDate,
                                                  Long fiscalYearId,
                                                  String reference) {
        BigDecimal cost = money(asset.getAcquisitionCost());
        if (cost.signum() <= 0) {
            return null;
        }
        LocalDate date = commissionDate == null ? LocalDate.now() : commissionDate;
        Long fyId = resolveFiscalYearId(date, fiscalYearId);
        AssetPostingProfile profile = resolveProfile(asset);
        Long campusId = campusId(asset);
        Long costCenterId = costCenterId(asset);
        String narration = "Commissioning of asset " + asset.getAssetNumber()
                + " - transfer from construction in progress";
        List<PostJournalLine> lines = List.of(
                line(fyId, profile.getAssetAccountNumber(), campusId, costCenterId, cost, ZERO, narration),
                line(fyId, profile.getCipAccountNumber(), campusId, costCenterId, ZERO, cost, narration)
        );
        return recordAndPost(asset, EVENT_COMMISSIONING, date, cost, fyId, campusId, costCenterId,
                reference, narration, lines);
    }

    @Override
    public AssetBookTransaction postDepreciation(Asset asset,
                                                 BigDecimal amount,
                                                 LocalDate entryDate,
                                                 String description,
                                                 Long fiscalYearId,
                                                 String reference) {
        return postDepreciationAtDimension(asset, campusId(asset), costCenterId(asset),
                amount, entryDate, description, fiscalYearId, reference);
    }

    @Override
    public AssetBookTransaction postDepreciationAtDimension(Asset asset,
                                                            Long campusId,
                                                            Long costCenterId,
                                                            BigDecimal amount,
                                                            LocalDate entryDate,
                                                            String description,
                                                            Long fiscalYearId,
                                                            String reference) {
        BigDecimal value = money(amount);
        if (value.signum() <= 0) {
            return null;
        }
        LocalDate date = entryDate == null ? LocalDate.now() : entryDate;
        Long fyId = resolveFiscalYearId(date, fiscalYearId);
        AssetPostingProfile profile = resolveProfile(asset);
        String narration = description != null ? description
                : "Depreciation of asset " + asset.getAssetNumber();
        List<PostJournalLine> lines = List.of(
                line(fyId, profile.getDepreciationExpenseAccountNumber(), campusId, costCenterId, value, ZERO, narration),
                line(fyId, profile.getAccumulatedDepreciationAccountNumber(), campusId, costCenterId, ZERO, value, narration)
        );
        return recordAndPost(asset, EVENT_DEPRECIATION, date, value, fyId, campusId, costCenterId,
                reference, narration, lines);
    }

    @Override
    public AssetBookTransaction postDepreciationReclass(Asset asset,
                                                        Long fromCampusId,
                                                        Long fromCostCenterId,
                                                        Long toCampusId,
                                                        Long toCostCenterId,
                                                        BigDecimal amount,
                                                        LocalDate entryDate,
                                                        String description,
                                                        Long fiscalYearId,
                                                        String reference) {
        BigDecimal value = money(amount);
        if (value.signum() <= 0) {
            return null;
        }
        LocalDate date = entryDate == null ? LocalDate.now() : entryDate;
        Long fyId = resolveFiscalYearId(date, fiscalYearId);
        AssetPostingProfile profile = resolveProfile(asset);
        String narration = description != null ? description
                : "Depreciation campus reallocation for asset " + asset.getAssetNumber();
        List<PostJournalLine> lines = List.of(
                line(fyId, profile.getAccumulatedDepreciationAccountNumber(), fromCampusId, fromCostCenterId, value, ZERO, narration),
                line(fyId, profile.getDepreciationExpenseAccountNumber(), fromCampusId, fromCostCenterId, ZERO, value, narration),
                line(fyId, profile.getDepreciationExpenseAccountNumber(), toCampusId, toCostCenterId, value, ZERO, narration),
                line(fyId, profile.getAccumulatedDepreciationAccountNumber(), toCampusId, toCostCenterId, ZERO, value, narration)
        );
        return recordAndPost(asset, EVENT_DEPRECIATION, date, value, fyId, toCampusId, toCostCenterId,
                reference, narration, lines);
    }

    @Override
    public AssetBookTransaction postTransfer(Asset asset,
                                             AssetTransfer transfer,
                                             Long fiscalYearId) {
        if (!Boolean.TRUE.equals(asset.getCapitalized())) {
            return null;
        }
        LocalDate date = transfer.getEffectiveDate() == null ? LocalDate.now() : transfer.getEffectiveDate();
        Long fyId = resolveFiscalYearId(date, fiscalYearId);
        AssetPostingProfile profile = resolveProfile(asset);
        Long fromCampus = campusId(asset);
        Long fromCostCenter = costCenterId(asset);
        Long toCampus = transfer.getToCampus() == null ? fromCampus : transfer.getToCampus().getId();
        Long toCostCenter = transfer.getToCostCenter() == null ? fromCostCenter : transfer.getToCostCenter().getId();

        BigDecimal cost = money(asset.getAcquisitionCost());
        BigDecimal accumDep = money(asset.getAccumulatedDepreciation());
        BigDecimal impairment = money(asset.getImpairmentAmount());
        List<PostJournalLine> lines = new ArrayList<>();
        String narration = "Asset transfer " + asset.getAssetNumber() + " to "
                + (transfer.getToCampus() != null ? transfer.getToCampus().getName() : "new campus");
        String costAccount = Boolean.TRUE.equals(asset.getConstructionInProgress())
                ? profile.getCipAccountNumber() : profile.getAssetAccountNumber();
        if (cost.signum() > 0) {
            lines.add(line(fyId, costAccount, toCampus, toCostCenter, cost, ZERO, narration));
            lines.add(line(fyId, costAccount, fromCampus, fromCostCenter, ZERO, cost, narration));
        }
        if (accumDep.signum() > 0) {
            lines.add(line(fyId, profile.getAccumulatedDepreciationAccountNumber(), fromCampus, fromCostCenter, accumDep, ZERO, narration));
            lines.add(line(fyId, profile.getAccumulatedDepreciationAccountNumber(), toCampus, toCostCenter, ZERO, accumDep, narration));
        }
        if (impairment.signum() > 0) {
            lines.add(line(fyId, profile.getAccumulatedImpairmentAccountNumber(), fromCampus, fromCostCenter, impairment, ZERO, narration));
            lines.add(line(fyId, profile.getAccumulatedImpairmentAccountNumber(), toCampus, toCostCenter, ZERO, impairment, narration));
        }
        if ("INTER_ENTITY".equalsIgnoreCase(transfer.getTransferType())) {
            BigDecimal netBookValue = cost.subtract(accumDep).subtract(impairment);
            if (netBookValue.signum() > 0) {
                lines.add(line(fyId, profile.getIntercompanyReceivableAccountNumber(), fromCampus, fromCostCenter,
                        netBookValue, ZERO, narration + " - intercompany receivable"));
                lines.add(line(fyId, profile.getIntercompanyPayableAccountNumber(), toCampus, toCostCenter,
                        ZERO, netBookValue, narration + " - intercompany payable"));
            }
        }
        if (lines.isEmpty()) {
            return null;
        }
        return recordAndPost(asset, EVENT_TRANSFER, date, cost, fyId, toCampus, toCostCenter,
                transfer.getId() == null ? null : "TRF-" + transfer.getId(), narration, lines);
    }

    @Override
    public AssetBookTransaction postDisposal(Asset asset,
                                             AssetDisposal disposal,
                                             BigDecimal saleProceeds,
                                             String proceedsAccountNumber,
                                             Long fiscalYearId) {
        if (!Boolean.TRUE.equals(asset.getCapitalized())) {
            return null;
        }
        LocalDate date = disposal.getDateDisposed() == null ? LocalDate.now() : disposal.getDateDisposed();
        Long fyId = resolveFiscalYearId(date, fiscalYearId);
        AssetPostingProfile profile = resolveProfile(asset);
        Long campusId = campusId(asset);
        Long costCenterId = costCenterId(asset);
        BigDecimal cost = money(asset.getAcquisitionCost());
        BigDecimal accumDep = money(asset.getAccumulatedDepreciation());
        BigDecimal impairment = money(asset.getImpairmentAmount());
        BigDecimal proceeds = money(saleProceeds);
        BigDecimal netBookValue = cost.subtract(accumDep).subtract(impairment);
        BigDecimal gainLoss = proceeds.subtract(netBookValue);

        String narration = "Disposal of asset " + asset.getAssetNumber()
                + (StringUtils.hasText(disposal.getDisposalType()) ? " (" + disposal.getDisposalType() + ")" : "");
        List<PostJournalLine> lines = new ArrayList<>();
        if (accumDep.signum() > 0) {
            lines.add(line(fyId, profile.getAccumulatedDepreciationAccountNumber(), campusId, costCenterId,
                    accumDep, ZERO, narration));
        }
        if (impairment.signum() > 0) {
            lines.add(line(fyId, profile.getAccumulatedImpairmentAccountNumber(), campusId, costCenterId,
                    impairment, ZERO, narration));
        }
        if (proceeds.signum() > 0) {
            lines.add(line(fyId, accountOr(proceedsAccountNumber, "1100"), campusId, costCenterId,
                    proceeds, ZERO, narration + " - sale proceeds"));
        }
        if (gainLoss.signum() < 0) {
            lines.add(line(fyId, profile.getDisposalLossAccountNumber(), campusId, costCenterId,
                    gainLoss.abs(), ZERO, narration + " - loss on disposal"));
        }
        if (cost.signum() > 0) {
            String costCreditAccount = Boolean.TRUE.equals(asset.getConstructionInProgress())
                    ? profile.getCipAccountNumber() : profile.getAssetAccountNumber();
            lines.add(line(fyId, costCreditAccount, campusId, costCenterId,
                    ZERO, cost, narration + " - cost derecognised"));
        }
        if (gainLoss.signum() > 0) {
            lines.add(line(fyId, profile.getDisposalGainAccountNumber(), campusId, costCenterId,
                    ZERO, gainLoss, narration + " - gain on disposal"));
        }
        if (lines.isEmpty()) {
            return null;
        }
        return recordAndPost(asset, EVENT_DISPOSAL, date, proceeds.signum() > 0 ? proceeds : netBookValue,
                fyId, campusId, costCenterId,
                disposal.getId() == null ? null : "DISP-" + disposal.getId(), narration, lines);
    }

    @Override
    public void consumeBudget(Long budgetId,
                              Long fiscalYearId,
                              Long costCenterId,
                              String accountNumber,
                              BigDecimal amount,
                              String context) {
        if (budgetId == null) {
            return;
        }
        BigDecimal value = money(amount);
        if (value.signum() <= 0) {
            return;
        }
        FinanceBudget budget = budgetRepository.findByIdAndDeletedFalse(budgetId)
                .orElseThrow(() -> new RecordNotFoundException("Budget not found: " + budgetId));
        if (StringUtils.hasText(budget.getStatus()) && !STATUS_ACTIVE.equalsIgnoreCase(budget.getStatus().trim())) {
            throw new InvalidRequestException("Budget " + budget.getName() + " is not ACTIVE (status: "
                    + budget.getStatus() + ")");
        }
        if (fiscalYearId != null && budget.getFiscalYearId() != null
                && !budget.getFiscalYearId().equals(fiscalYearId)) {
            throw new InvalidRequestException("Budget " + budget.getName()
                    + " belongs to a different fiscal year");
        }
        if (costCenterId != null && budget.getCostCenterId() != null
                && !budget.getCostCenterId().equals(costCenterId)) {
            throw new InvalidRequestException("Budget " + budget.getName()
                    + " is allocated to a different cost centre");
        }
        BigDecimal budgetAmount = money(budget.getBudgetAmount());
        BigDecimal consumed = money(budget.getConsumedAmount());
        BigDecimal remaining = budgetAmount.subtract(consumed);
        if (value.compareTo(remaining) > 0) {
            throw new InvalidRequestException(context + " exceeds available budget " + budget.getName()
                    + ": requested " + value.toPlainString() + ", remaining " + remaining.toPlainString());
        }
        budget.setConsumedAmount(consumed.add(value));
        budgetRepository.save(budget);
    }

    @Override
    @Transactional(readOnly = true)
    public ReconciliationReport reconcile(Long fiscalYearId) {
        Long fyId = resolveFiscalYearId(LocalDate.now(), fiscalYearId);
        FiscalYear fiscalYear = fiscalYearRepository.findById(fyId)
                .orElseThrow(() -> new RecordNotFoundException("Fiscal year not found: " + fyId));

        Set<String> assetAccounts = new LinkedHashSet<>();
        Set<String> accumDepAccounts = new LinkedHashSet<>();
        Set<String> accumImpAccounts = new LinkedHashSet<>();
        for (AssetPostingProfile profile : profileRepository.findByDeletedFalseOrderByClassificationIdAscNameAsc()) {
            assetAccounts.add(profile.getAssetAccountNumber());
            assetAccounts.add(profile.getCipAccountNumber());
            accumDepAccounts.add(profile.getAccumulatedDepreciationAccountNumber());
            accumImpAccounts.add(profile.getAccumulatedImpairmentAccountNumber());
        }
        assetAccounts.add("1500");
        assetAccounts.add("1550");
        accumDepAccounts.add("1600");
        accumImpAccounts.add("1610");

        Map<Long, Campus> campuses = new LinkedHashMap<>();
        for (Campus campus : campusRepository.findAll()) {
            if (!campus.isDeleted()) {
                campuses.put(campus.getId(), campus);
            }
        }

        Map<Long, BigDecimal[]> physical = new LinkedHashMap<>();
        Map<Long, Integer> assetCounts = new LinkedHashMap<>();
        long capitalizedCount = 0;
        long disposedCount = 0;
        long uncapitalizedCount = 0;
        for (Asset asset : assetRepository.findByDeletedFalse()) {
            boolean disposed = "DISPOSED".equalsIgnoreCase(asset.getStatus());
            if (disposed) {
                disposedCount++;
                continue;
            }
            if (!Boolean.TRUE.equals(asset.getCapitalized())) {
                uncapitalizedCount++;
                continue;
            }
            capitalizedCount++;
            Long key = asset.getCampus() == null ? 0L : asset.getCampus().getId();
            BigDecimal[] sums = physical.computeIfAbsent(key, ignored -> new BigDecimal[]{ZERO, ZERO, ZERO});
            sums[0] = sums[0].add(money(asset.getAcquisitionCost()));
            sums[1] = sums[1].add(money(asset.getAccumulatedDepreciation()));
            sums[2] = sums[2].add(money(asset.getImpairmentAmount()));
            assetCounts.merge(key, 1, Integer::sum);
        }

        Set<String> allAccounts = new LinkedHashSet<>();
        allAccounts.addAll(assetAccounts);
        allAccounts.addAll(accumDepAccounts);
        allAccounts.addAll(accumImpAccounts);
        Map<Long, Map<String, BigDecimal>> glByCampus = new LinkedHashMap<>();
        if (!allAccounts.isEmpty()) {
            String placeholders = String.join(",", Collections.nCopies(allAccounts.size(), "?"));
            String sql = "select coalesce(jel.campus_id, 0) as campus_id, la.account_number, "
                    + "coalesce(sum(case when la.normal_balance = 'DEBIT' "
                    + "then coalesce(jel.base_debit, 0) - coalesce(jel.base_credit, 0) "
                    + "else coalesce(jel.base_credit, 0) - coalesce(jel.base_debit, 0) end), 0) as balance "
                    + "from public.journal_entry_line jel "
                    + "join public.journal_entry j on j.id = jel.journal_entry_id "
                    + "join public.ledger_account la on la.id = jel.ledger_account_id "
                    + "where j.status = 'POSTED' and coalesce(j.deleted, false) = false "
                    + "and j.fiscal_year_id = ? and la.account_number in (" + placeholders + ") "
                    + "group by 1, 2";
            List<Object> args = new ArrayList<>();
            args.add(fyId);
            args.addAll(allAccounts);
            jdbcTemplate.query(sql, rs -> {
                long campusId = rs.getLong(1);
                String accountNumber = rs.getString(2);
                BigDecimal balance = rs.getBigDecimal(3) == null ? ZERO : rs.getBigDecimal(3);
                glByCampus.computeIfAbsent(campusId, ignored -> new LinkedHashMap<>())
                        .merge(accountNumber, balance, BigDecimal::add);
            }, args.toArray());
        }

        Set<Long> keys = new LinkedHashSet<>();
        keys.addAll(physical.keySet());
        keys.addAll(glByCampus.keySet());
        List<ReconciliationCampus> campusRows = new ArrayList<>();
        BigDecimal tPhysicalCost = ZERO, tPhysicalAccum = ZERO, tPhysicalImp = ZERO, tPhysicalNbv = ZERO;
        BigDecimal tGlAsset = ZERO, tGlAccum = ZERO, tGlImp = ZERO, tGlNbv = ZERO;
        for (Long key : keys) {
            BigDecimal[] sums = physical.getOrDefault(key, new BigDecimal[]{ZERO, ZERO, ZERO});
            BigDecimal physicalCost = sums[0];
            BigDecimal physicalAccum = sums[1];
            BigDecimal physicalImp = sums[2];
            BigDecimal physicalNbv = physicalCost.subtract(physicalAccum).subtract(physicalImp);
            Map<String, BigDecimal> accounts = glByCampus.getOrDefault(key, Map.of());
            BigDecimal glAsset = sumAccounts(accounts, assetAccounts);
            BigDecimal glAccum = sumAccounts(accounts, accumDepAccounts);
            BigDecimal glImp = sumAccounts(accounts, accumImpAccounts);
            BigDecimal glNbv = glAsset.subtract(glAccum).subtract(glImp);
            BigDecimal costDiff = physicalCost.subtract(glAsset);
            BigDecimal accumDiff = physicalAccum.subtract(glAccum);
            BigDecimal nbvDiff = physicalNbv.subtract(glNbv);
            boolean balanced = isZero(costDiff) && isZero(accumDiff) && isZero(nbvDiff);
            int count = assetCounts.getOrDefault(key, 0);
            boolean hasGl = !accounts.isEmpty();
            if (count == 0 && !hasGl && key != 0L) {
                continue;
            }
            Campus campus = campuses.get(key);
            String campusName = key == 0L ? "Unassigned" : (campus != null ? campus.getName() : "Campus #" + key);
            campusRows.add(new ReconciliationCampus(key, campusName,
                    physicalCost, physicalAccum, physicalImp, physicalNbv,
                    glAsset, glAccum, glImp, glNbv,
                    costDiff, accumDiff, nbvDiff, balanced, count));
            tPhysicalCost = tPhysicalCost.add(physicalCost);
            tPhysicalAccum = tPhysicalAccum.add(physicalAccum);
            tPhysicalImp = tPhysicalImp.add(physicalImp);
            tPhysicalNbv = tPhysicalNbv.add(physicalNbv);
            tGlAsset = tGlAsset.add(glAsset);
            tGlAccum = tGlAccum.add(glAccum);
            tGlImp = tGlImp.add(glImp);
            tGlNbv = tGlNbv.add(glNbv);
        }
        campusRows.sort((a, b) -> a.campusName().compareToIgnoreCase(b.campusName()));
        BigDecimal tCostDiff = tPhysicalCost.subtract(tGlAsset);
        BigDecimal tAccumDiff = tPhysicalAccum.subtract(tGlAccum);
        BigDecimal tNbvDiff = tPhysicalNbv.subtract(tGlNbv);
        boolean tBalanced = isZero(tCostDiff) && isZero(tAccumDiff) && isZero(tNbvDiff);
        return new ReconciliationReport(fyId, fiscalYear.getYearName(),
                tPhysicalCost, tPhysicalAccum, tPhysicalImp, tPhysicalNbv,
                tGlAsset, tGlAccum, tGlImp, tGlNbv,
                tCostDiff, tAccumDiff, tNbvDiff, tBalanced,
                capitalizedCount, disposedCount, uncapitalizedCount, campusRows);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssetPostingProfile> listProfiles() {
        return profileRepository.findByDeletedFalseOrderByClassificationIdAscNameAsc();
    }

    @Override
    public AssetPostingProfile saveProfile(Long id, AssetPostingProfileCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Posting profile payload is required");
        }
        AssetPostingProfile profile = id == null ? new AssetPostingProfile() : profileRepository
                .findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new RecordNotFoundException("Asset posting profile not found: " + id));
        if (command.classificationId() != null) {
            ProfileValidator.requireText(command.name(), "Posting profile name");
            profileRepository.findFirstByClassificationIdAndDeletedFalse(command.classificationId())
                    .filter(other -> id == null || !other.getId().equals(id))
                    .ifPresent(other -> {
                        throw new InvalidRequestException("A posting profile already exists for this classification");
                    });
            profile.setClassificationId(command.classificationId());
            profile.setName(command.name().trim());
        } else {
            profile.setClassificationId(null);
            profile.setName(StringUtils.hasText(command.name()) ? command.name().trim() : "Default asset posting profile");
        }
        profile.setAssetAccountNumber(accountNumber(command.assetAccountNumber(), profile.getAssetAccountNumber(), "Asset account"));
        profile.setCipAccountNumber(accountNumber(
                command.cipAccountNumber(), profile.getCipAccountNumber(),
                "Construction in progress account"));
        profile.setAccumulatedDepreciationAccountNumber(accountNumber(
                command.accumulatedDepreciationAccountNumber(), profile.getAccumulatedDepreciationAccountNumber(),
                "Accumulated depreciation account"));
        profile.setDepreciationExpenseAccountNumber(accountNumber(
                command.depreciationExpenseAccountNumber(), profile.getDepreciationExpenseAccountNumber(),
                "Depreciation expense account"));
        profile.setMaintenanceExpenseAccountNumber(accountNumber(
                command.maintenanceExpenseAccountNumber(), profile.getMaintenanceExpenseAccountNumber(),
                "Maintenance expense account"));
        profile.setImpairmentLossAccountNumber(accountNumber(
                command.impairmentLossAccountNumber(), profile.getImpairmentLossAccountNumber(),
                "Impairment loss account"));
        profile.setAccumulatedImpairmentAccountNumber(accountNumber(
                command.accumulatedImpairmentAccountNumber(), profile.getAccumulatedImpairmentAccountNumber(),
                "Accumulated impairment account"));
        profile.setDisposalGainAccountNumber(accountNumber(
                command.disposalGainAccountNumber(), profile.getDisposalGainAccountNumber(),
                "Disposal gain account"));
        profile.setDisposalLossAccountNumber(accountNumber(
                command.disposalLossAccountNumber(), profile.getDisposalLossAccountNumber(),
                "Disposal loss account"));
        profile.setPayableAccountNumber(accountNumber(
                command.payableAccountNumber(), profile.getPayableAccountNumber(),
                "Payable / settlement account"));
        profile.setIntercompanyReceivableAccountNumber(accountNumber(
                command.intercompanyReceivableAccountNumber(), profile.getIntercompanyReceivableAccountNumber(),
                "Intercompany receivable account"));
        profile.setIntercompanyPayableAccountNumber(accountNumber(
                command.intercompanyPayableAccountNumber(), profile.getIntercompanyPayableAccountNumber(),
                "Intercompany payable account"));
        return profileRepository.save(profile);
    }

    // ---- helpers ---------------------------------------------------------------

    private AssetBookTransaction recordAndPost(Asset asset,
                                               String eventType,
                                               LocalDate eventDate,
                                               BigDecimal amount,
                                               Long fiscalYearId,
                                               Long campusId,
                                               Long costCenterId,
                                               String reference,
                                               String description,
                                               List<PostJournalLine> lines) {
        if (lines == null || lines.isEmpty()) {
            return null;
        }
        AssetBookTransaction transaction = new AssetBookTransaction();
        transaction.setAsset(asset);
        transaction.setEventType(eventType);
        transaction.setEventDate(eventDate);
        transaction.setAmount(money(amount));
        transaction.setFiscalYearId(fiscalYearId);
        transaction.setCampusId(campusId);
        transaction.setCostCenterId(costCenterId);
        transaction.setSourceReference(truncate(reference, 120));
        transaction.setDescription(truncate(description, 500));
        transaction = transactionRepository.saveAndFlush(transaction);

        PostJournalCommand command = new PostJournalCommand();
        command.setEntryNumber("FA-" + eventType + "-" + transaction.getId());
        command.setEntryDate(eventDate);
        command.setDescription(truncate(description, 500));
        command.setFiscalYearId(fiscalYearId);
        command.setSourceDocumentType("ASSET_" + eventType);
        command.setSourceDocumentId(transaction.getId());
        command.setLines(lines);
        JournalEntry journal = postingService.post(command);
        transaction.setJournalEntryId(journal.getId());
        return transactionRepository.save(transaction);
    }

    private PostJournalLine line(Long fiscalYearId,
                                 String accountNumber,
                                 Long campusId,
                                 Long costCenterId,
                                 BigDecimal debit,
                                 BigDecimal credit,
                                 String narration) {
        LedgerAccount account = ledgerAccountRepository
                .findByAccountNumberAndFiscalYearId(accountNumber, fiscalYearId)
                .orElseThrow(() -> new InvalidRequestException("Ledger account " + accountNumber
                        + " not found for fiscal year " + fiscalYearId));
        PostJournalLine line = new PostJournalLine();
        line.setLedgerAccountId(account.getId());
        line.setCampusId(campusId);
        line.setCostCenterId(costCenterId);
        line.setDebitAmount(money(debit));
        line.setCreditAmount(money(credit));
        line.setNarration(truncate(narration, 500));
        return line;
    }

    private Long campusId(Asset asset) {
        return asset != null && asset.getCampus() != null ? asset.getCampus().getId() : null;
    }

    private Long costCenterId(Asset asset) {
        return asset != null && asset.getCostCenter() != null ? asset.getCostCenter().getId() : null;
    }

    private BigDecimal sumAccounts(Map<String, BigDecimal> balances, Collection<String> accounts) {
        BigDecimal total = ZERO;
        for (String account : accounts) {
            total = total.add(balances.getOrDefault(account, ZERO));
        }
        return total;
    }

    private boolean isZero(BigDecimal value) {
        return value.abs().compareTo(new BigDecimal("0.01")) < 0;
    }

    private BigDecimal money(BigDecimal value) {
        return (value == null ? BigDecimal.ZERO : value).setScale(4, RoundingMode.HALF_UP);
    }

    private String accountOr(String value, String fallback) {
        return StringUtils.hasText(value) ? value.trim() : fallback;
    }

    private String accountNumber(String value, String fallback, String label) {
        if (!StringUtils.hasText(value)) {
            return fallback;
        }
        return value.trim();
    }

    private String truncate(String value, int max) {
        if (value == null) {
            return null;
        }
        return value.length() <= max ? value : value.substring(0, max);
    }

    private static final class ProfileValidator {
        private static void requireText(String value, String label) {
            if (!StringUtils.hasText(value)) {
                throw new InvalidRequestException(label + " is required");
            }
        }
    }
}
