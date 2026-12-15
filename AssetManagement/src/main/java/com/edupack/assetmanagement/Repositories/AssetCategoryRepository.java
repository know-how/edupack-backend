package com.edupack.assetmanagement.Repositories;

import com.edupack.assetmanagement.Model.AssetCategory;
import com.edupack.commons.jpa.BaseDao;

import java.util.List;
import java.util.Optional;

public interface AssetCategoryRepository extends BaseDao<AssetCategory> {

    Optional<AssetCategory> findByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCase(String code);

    List<AssetCategory> findByDeletedFalseOrderByCategoryAsc();
}
