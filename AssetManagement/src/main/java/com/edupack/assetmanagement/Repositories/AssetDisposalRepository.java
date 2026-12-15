package com.edupack.assetmanagement.Repositories;

import com.edupack.assetmanagement.Model.AssetDisposal;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AssetDisposalRepository extends BaseDao<AssetDisposal> {

    Page<AssetDisposal> findByDeletedFalse(Pageable pageable);

    List<AssetDisposal> findByAssetIdOrderByDateDisposedDescIdDesc(Long assetId);

    boolean existsByAssetId(Long assetId);

    long countByDeletedFalse();
}
