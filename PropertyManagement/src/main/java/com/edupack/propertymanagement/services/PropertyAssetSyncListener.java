package com.edupack.propertymanagement.services;

import com.edupack.assetmanagement.events.AssetDisposedEvent;
import com.edupack.assetmanagement.events.AssetTransferCompletedEvent;
import com.edupack.propertymanagement.Model.PropertyDetail;
import com.edupack.propertymanagement.Repositories.PropertyDetailRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Mirrors fixed-asset lifecycle events back to the physical/legal property
 * register so both ledgers stay aligned (ISO/TS 55010).
 */
@Component
@RequiredArgsConstructor
public class PropertyAssetSyncListener {

    private final PropertyDetailRepository propertyDetailRepository;

    @EventListener
    public void onTransferCompleted(AssetTransferCompletedEvent event) {
        propertyDetailRepository.findFirstByAssetIdAndDeletedFalse(event.assetId()).ifPresent(property -> {
            if (event.toCampusId() != null) {
                property.setCampusId(event.toCampusId());
            }
            if (event.toLocationId() != null) {
                property.setLocationId(event.toLocationId());
            }
            if (event.toCostCenterId() != null) {
                property.setCostCenterId(event.toCostCenterId());
            }
            if (event.toDepartmentId() != null) {
                property.setDepartmentId(event.toDepartmentId());
            }
            if (event.toFundSource() != null) {
                property.setFundSource(event.toFundSource());
            }
            propertyDetailRepository.save(property);
        });
    }

    @EventListener
    public void onAssetDisposed(AssetDisposedEvent event) {
        propertyDetailRepository.findFirstByAssetIdAndDeletedFalse(event.assetId()).ifPresent(property -> {
            property.setStatus(PropertyDetail.STATUS_DISPOSED);
            propertyDetailRepository.save(property);
        });
    }
}
