package com.edupack.assetmanagement.services;

import com.edupack.assetmanagement.Model.Asset;
import com.edupack.assetmanagement.Model.AssetBookTransaction;
import com.edupack.assetmanagement.Model.AssetDisposal;
import com.edupack.assetmanagement.Model.AssetImpairment;
import com.edupack.assetmanagement.Model.AssetMaintenance;
import com.edupack.assetmanagement.Model.AssetTransfer;
import com.edupack.assetmanagement.services.commands.ApproveAssetTransferCommand;
import com.edupack.assetmanagement.services.commands.CommissionAssetCommand;
import com.edupack.assetmanagement.services.commands.CreateAssetCommand;
import com.edupack.assetmanagement.services.commands.CreateAssetTransferCommand;
import com.edupack.assetmanagement.services.commands.DisposeAssetCommand;
import com.edupack.assetmanagement.services.commands.ExecuteAssetTransferCommand;
import com.edupack.assetmanagement.services.commands.ImpairAssetCommand;
import com.edupack.assetmanagement.services.commands.MaintainAssetCommand;
import com.edupack.assetmanagement.services.commands.RegisterFleetAssetCommand;
import com.edupack.assetmanagement.services.commands.RegisterPropertyAssetCommand;
import com.edupack.assetmanagement.services.commands.RejectAssetTransferCommand;
import com.edupack.assetmanagement.services.commands.RunDepreciationCommand;
import com.edupack.assetmanagement.services.commands.UpdateAssetCommand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface AssetService {

    record DashboardStats(long workingCount,
                          long faultCount,
                          long disposedCount,
                          long maintenanceCount,
                          long disposalCount,
                          long capitalizedCount,
                          long pendingTransferCount,
                          BigDecimal totalAcquisitionCost,
                          BigDecimal totalAccumulatedDepreciation,
                          BigDecimal totalNetBookValue) {
    }

    record DepreciationRunResult(LocalDate runDate,
                                 Long fiscalYearId,
                                 int assetsProcessed,
                                 int assetsDepreciated,
                                 int journalsPosted,
                                 BigDecimal totalDepreciation) {
    }

    Asset register(CreateAssetCommand command);

    Asset registerFromFleet(RegisterFleetAssetCommand command);

    Asset registerFromProperty(RegisterPropertyAssetCommand command);

    Asset commissionAsset(Long assetId, CommissionAssetCommand command);

    Page<Asset> list(Pageable pageable,
                     String search,
                     String status,
                     Long locationId,
                     Long groupId,
                     Long campusId);

    Asset get(Long id);

    Asset update(Long id, UpdateAssetCommand command);

    AssetMaintenance maintain(Long assetId, MaintainAssetCommand command);

    AssetDisposal dispose(Long assetId, DisposeAssetCommand command);

    List<AssetMaintenance> listMaintenance(Long assetId);

    Page<AssetDisposal> listDisposals(Pageable pageable);

    DashboardStats dashboard();

    AssetImpairment impair(Long assetId, ImpairAssetCommand command);

    List<AssetImpairment> listImpairments(Long assetId);

    DepreciationRunResult runDepreciation(RunDepreciationCommand command);

    AssetTransfer requestTransfer(Long assetId, CreateAssetTransferCommand command);

    AssetTransfer approveTransfer(Long transferId, ApproveAssetTransferCommand command);

    AssetTransfer rejectTransfer(Long transferId, RejectAssetTransferCommand command);

    AssetTransfer executeTransfer(Long transferId, ExecuteAssetTransferCommand command);

    Page<AssetTransfer> listTransfers(Pageable pageable);

    List<AssetTransfer> listAssetTransfers(Long assetId);

    List<AssetBookTransaction> ledger(Long assetId);

    AssetAccountingService.ReconciliationReport reconciliation(Long fiscalYearId);

    void syncCustodian(Long assetId, String custodian);
}
