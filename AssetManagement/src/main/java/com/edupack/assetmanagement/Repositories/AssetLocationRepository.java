package com.edupack.assetmanagement.Repositories;

import com.edupack.assetmanagement.Model.AssetLocation;
import com.edupack.commons.jpa.BaseDao;

import java.util.List;
import java.util.Optional;

public interface AssetLocationRepository extends BaseDao<AssetLocation> {

    Optional<AssetLocation> findByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCase(String code);

    List<AssetLocation> findByDeletedFalseOrderByLocationNameAsc();

    Optional<AssetLocation> findFirstByCampusIdAndDeletedFalse(Long campusId);
}
