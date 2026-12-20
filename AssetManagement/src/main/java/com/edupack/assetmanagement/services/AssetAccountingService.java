package com.edupack.assetmanagement.services;

import com.edupack.assetmanagement.Model.Asset;
import com.edupack.assetmanagement.Model.AssetBookTransaction;
import com.edupack.assetmanagement.Model.AssetDisposal;
import com.edupack.assetmanagement.Model.AssetImpairment;
import com.edupack.assetmanagement.Model.AssetMaintenance;
import com.edupack.assetmanagement.Model.AssetPostingProfile;
import com.edupack.assetmanagement.Model.AssetTransfer;
import com.edupack.assetmanagement.services.commands.AssetPostingProfileCommand;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Bridges physical asset lifecycle events to general-ledger postings
 * (ISO/TS 55010 alignment between the physical and financial asset ledgers).
 */
public interface AssetAccountingService {

    AssetPostingProfile resolveProfile(Asset asset);

    Long resolveFiscalYearId(LocalDate eventDate, Long requestedFiscalYearId);

    AssetBookTransaction postAcquisition(Asset asset,
                                         BigDecimal amount,
                                         LocalDate acquisitionDate,
                                         Long budgetId,
                                         String creditAccountNumber,
                                         Long fiscalYearId,
                                         String reference);

    AssetBookTransaction postMaintenance(Asset asset,
                                         AssetMaintenance maintenance,
                                         boolean capitalize,
                                         Long budgetId,
                                         String creditAccountNumber,
                                         Long fiscalYearId);

    AssetBookTransaction postImpairment(Asset asset,
                                        AssetImpairment impairment,
                                        Long fiscalYearId);

    AssetBookTransaction postCommissioning(Asset asset,
                                           LocalDate commissionDate,
                                           Long fiscalYearId,
                                           String reference);

    AssetBookTransaction postDepreciation(Asset asset,
                                          BigDecimal amount,
                                          LocalDate entryDate,
                                          String description,
                                          Long fiscalYearId,
                                          String reference);

    AssetBookTransaction postDepreciationAtDimension(Asset asset,
                                                     Long campusId,
                                                     Long costCenterId,
                                                     BigDecimal amount,
                                                     LocalDate entryDate,
                                                     String description,
                                                     Long fiscalYearId,
                                                     String reference);

    AssetBookTransaction postDepreciationReclass(Asset asset,
                                                 Long fromCampusId,
                                                 Long fromCostCenterId,
                                                 Long toCampusId,
                                                 Long toCostCenterId,
                                                 BigDecimal amount,
                                                 LocalDate entryDate,
                                                 String description,
                                                 Long fiscalYearId,
                                                 String reference);

    AssetBookTransaction postTransfer(Asset asset,
                                      AssetTransfer transfer,
                                      Long fiscalYearId);

    AssetBookTransaction postDisposal(Asset asset,
                                      AssetDisposal disposal,
                                      BigDecimal saleProceeds,
                                      String proceedsAccountNumber,
                                      Long fiscalYearId);

    void consumeBudget(Long budgetId,
                       Long fiscalYearId,
                       Long costCenterId,
                       String accountNumber,
                       BigDecimal amount,
                       String context);

    ReconciliationReport reconcile(Long fiscalYearId);

    List<AssetPostingProfile> listProfiles();

    AssetPostingProfile saveProfile(Long id, AssetPostingProfileCommand command);

    record ReconciliationCampus(
            Long campusId,
            String campusName,
            BigDecimal physicalCost,
            BigDecimal physicalAccumulatedDepreciation,
            BigDecimal physicalImpairment,
            BigDecimal physicalNetBookValue,
            BigDecimal glAssetBalance,
            BigDecimal glAccumulatedDepreciation,
            BigDecimal glAccumulatedImpairment,
            BigDecimal glNetBookValue,
            BigDecimal costDifference,
            BigDecimal accumulatedDepreciationDifference,
            BigDecimal netBookValueDifference,
            boolean balanced,
            int assetCount) {
    }

    record ReconciliationReport(
            Long fiscalYearId,
            String fiscalYearName,
            BigDecimal physicalCost,
            BigDecimal physicalAccumulatedDepreciation,
            BigDecimal physicalImpairment,
            BigDecimal physicalNetBookValue,
            BigDecimal glAssetBalance,
            BigDecimal glAccumulatedDepreciation,
            BigDecimal glAccumulatedImpairment,
            BigDecimal glNetBookValue,
            BigDecimal costDifference,
            BigDecimal accumulatedDepreciationDifference,
            BigDecimal netBookValueDifference,
            boolean balanced,
            long capitalizedAssetCount,
            long disposedAssetCount,
            long uncapitalizedAssetCount,
            List<ReconciliationCampus> campuses) {
    }
}
