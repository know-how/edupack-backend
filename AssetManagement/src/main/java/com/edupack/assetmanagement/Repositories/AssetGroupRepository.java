package com.edupack.assetmanagement.Repositories;

import com.edupack.assetmanagement.Model.AssetGroup;
import com.edupack.commons.jpa.BaseDao;

import java.util.List;
import java.util.Optional;

public interface AssetGroupRepository extends BaseDao<AssetGroup> {

    Optional<AssetGroup> findByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByTypeId(Long typeId);

    List<AssetGroup> findByDeletedFalseOrderByGroupNameAsc();

    List<AssetGroup> findByTypeIdAndDeletedFalseOrderByGroupNameAsc(Long typeId);
}
