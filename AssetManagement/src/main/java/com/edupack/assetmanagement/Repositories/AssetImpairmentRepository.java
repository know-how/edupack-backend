package com.edupack.assetmanagement.Repositories;

import com.edupack.assetmanagement.Model.AssetImpairment;
import com.edupack.commons.jpa.BaseDao;

import java.util.List;

public interface AssetImpairmentRepository extends BaseDao<AssetImpairment> {

    List<AssetImpairment> findByAssetIdOrderByImpairmentDateDescIdDesc(Long assetId);
}
