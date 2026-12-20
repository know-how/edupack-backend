package com.edupack.assetmanagement.Repositories;

import com.edupack.assetmanagement.Model.AssetTransfer;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface AssetTransferRepository extends BaseDao<AssetTransfer> {

    Optional<AssetTransfer> findByIdAndDeletedFalse(Long id);

    Page<AssetTransfer> findByDeletedFalse(Pageable pageable);

    List<AssetTransfer> findByAssetIdOrderByIdDesc(Long assetId);

    boolean existsByAssetIdAndApprovalStatusIn(Long assetId, Collection<String> statuses);

    long countByApprovalStatusAndDeletedFalse(String approvalStatus);
}
