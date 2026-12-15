package com.edupack.assetmanagement.Repositories;

import com.edupack.assetmanagement.Model.AssetMaintenance;
import com.edupack.commons.jpa.BaseDao;

import java.util.List;

public interface AssetMaintenanceRepository extends BaseDao<AssetMaintenance> {

    List<AssetMaintenance> findByAssetIdOrderByDateMaintainedDescIdDesc(Long assetId);

    long countByAssetId(Long assetId);

    long countByDeletedFalse();
}
