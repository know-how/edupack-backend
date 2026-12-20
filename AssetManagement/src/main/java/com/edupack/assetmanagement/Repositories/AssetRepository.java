package com.edupack.assetmanagement.Repositories;

import com.edupack.assetmanagement.Model.Asset;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface AssetRepository extends BaseDao<Asset> {

    Optional<Asset> findByIdAndDeletedFalse(Long id);

    Optional<Asset> findByAssetNumberIgnoreCase(String assetNumber);

    boolean existsByAssetNumberIgnoreCase(String assetNumber);

    boolean existsBySerialNumberIgnoreCase(String serialNumber);

    boolean existsBySerialNumberIgnoreCaseAndIdNot(String serialNumber, Long id);

    List<Asset> findByStatus(String status);

    List<Asset> findByStatusIgnoreCase(String status);

    Page<Asset> findByStatusIgnoreCase(String status, Pageable pageable);

    long countByStatusAndDeletedFalse(String status);

    long countByGroupIdAndClassificationId(Long groupId, Long classificationId);

    boolean existsByClassificationId(Long classificationId);

    boolean existsByGroupId(Long groupId);

    boolean existsByLocationId(Long locationId);

    long countByDeletedFalse();

    List<Asset> findByDeletedFalse();

    List<Asset> findByCapitalizedTrueAndDeletedFalse();

    long countByCapitalizedTrueAndDeletedFalse();
}
