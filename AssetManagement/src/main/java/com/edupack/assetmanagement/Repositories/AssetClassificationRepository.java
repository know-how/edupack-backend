package com.edupack.assetmanagement.Repositories;

import com.edupack.assetmanagement.Model.AssetClassification;
import com.edupack.commons.jpa.BaseDao;

import java.util.List;
import java.util.Optional;

public interface AssetClassificationRepository extends BaseDao<AssetClassification> {

    Optional<AssetClassification> findByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCase(String code);

    List<AssetClassification> findByDeletedFalseOrderByClassificationAsc();
}
