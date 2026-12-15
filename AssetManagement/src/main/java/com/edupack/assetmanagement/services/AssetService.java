package com.edupack.assetmanagement.services;

import com.edupack.assetmanagement.Model.Asset;
import com.edupack.assetmanagement.Model.AssetDisposal;
import com.edupack.assetmanagement.Model.AssetMaintenance;
import com.edupack.assetmanagement.services.commands.CreateAssetCommand;
import com.edupack.assetmanagement.services.commands.DisposeAssetCommand;
import com.edupack.assetmanagement.services.commands.MaintainAssetCommand;
import com.edupack.assetmanagement.services.commands.UpdateAssetCommand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AssetService {

    record DashboardStats(long workingCount,
                          long faultCount,
                          long disposedCount,
                          long maintenanceCount,
                          long disposalCount) {
    }

    Asset register(CreateAssetCommand command);

    Page<Asset> list(Pageable pageable,
                     String search,
                     String status,
                     Long locationId,
                     Long groupId);

    Asset get(Long id);

    Asset update(Long id, UpdateAssetCommand command);

    AssetMaintenance maintain(Long assetId, MaintainAssetCommand command);

    AssetDisposal dispose(Long assetId, DisposeAssetCommand command);

    List<AssetMaintenance> listMaintenance(Long assetId);

    Page<AssetDisposal> listDisposals(Pageable pageable);

    DashboardStats dashboard();
}
