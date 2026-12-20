package com.edupack.assetmanagement.Repositories;

import com.edupack.assetmanagement.Model.AssetPostingProfile;
import com.edupack.commons.jpa.BaseDao;

import java.util.List;
import java.util.Optional;

public interface AssetPostingProfileRepository extends BaseDao<AssetPostingProfile> {

    List<AssetPostingProfile> findByDeletedFalseOrderByClassificationIdAscNameAsc();

    Optional<AssetPostingProfile> findByIdAndDeletedFalse(Long id);

    Optional<AssetPostingProfile> findFirstByClassificationIdAndDeletedFalse(Long classificationId);

    Optional<AssetPostingProfile> findFirstByClassificationIdIsNullAndDeletedFalse();
}
