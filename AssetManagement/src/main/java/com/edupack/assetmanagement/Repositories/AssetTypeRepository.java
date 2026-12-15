package com.edupack.assetmanagement.Repositories;

import com.edupack.assetmanagement.Model.AssetType;
import com.edupack.commons.jpa.BaseDao;

import java.util.List;
import java.util.Optional;

public interface AssetTypeRepository extends BaseDao<AssetType> {

    Optional<AssetType> findByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByCategoryId(Long categoryId);

    List<AssetType> findByDeletedFalseOrderByTypeNameAsc();

    List<AssetType> findByCategoryIdAndDeletedFalseOrderByTypeNameAsc(Long categoryId);
}
