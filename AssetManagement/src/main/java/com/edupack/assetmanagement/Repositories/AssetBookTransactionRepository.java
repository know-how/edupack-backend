package com.edupack.assetmanagement.Repositories;

import com.edupack.assetmanagement.Model.AssetBookTransaction;
import com.edupack.commons.jpa.BaseDao;

import java.util.List;
import java.util.Optional;

public interface AssetBookTransactionRepository extends BaseDao<AssetBookTransaction> {

    List<AssetBookTransaction> findByAssetIdOrderByEventDateDescIdDesc(Long assetId);

    Optional<AssetBookTransaction> findByJournalEntryId(Long journalEntryId);
}
