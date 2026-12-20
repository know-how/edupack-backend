package com.edupack.propertymanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.propertymanagement.Model.PropertyDetail;

import java.util.Optional;

public interface PropertyDetailRepository extends BaseDao<PropertyDetail> {

    Optional<PropertyDetail> findByAccountNumberIgnoreCase(String accountNumber);

    boolean existsByAccountNumberIgnoreCase(String accountNumber);

    boolean existsByFileNumberIgnoreCase(String fileNumber);

    boolean existsByFileBarcodeIgnoreCase(String fileBarcode);

    long countByDeletedFalse();

    Optional<PropertyDetail> findFirstByAssetIdAndDeletedFalse(Long assetId);
}
