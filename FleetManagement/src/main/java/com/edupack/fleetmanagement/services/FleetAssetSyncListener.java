package com.edupack.fleetmanagement.services;

import com.edupack.assetmanagement.events.AssetDisposedEvent;
import com.edupack.assetmanagement.events.AssetTransferCompletedEvent;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.fleetmanagement.Model.Vehicle;
import com.edupack.fleetmanagement.Repositories.VehicleRepository;
import com.edupack.fleetmanagement.services.VehicleService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Keeps the vehicle register aligned with the fixed-asset register when an
 * asset transfer is executed or an asset is disposed inside Asset Management.
 */
@Component
@RequiredArgsConstructor
public class FleetAssetSyncListener {

    private final VehicleRepository vehicleRepository;

    @EventListener
    public void onTransferCompleted(AssetTransferCompletedEvent event) {
        Vehicle vehicle = vehicleRepository.findFirstByAssetIdAndDeletedFalse(event.assetId()).orElse(null);
        if (vehicle == null) {
            return;
        }
        if (event.toCampusId() != null) {
            vehicle.setCampusId(event.toCampusId());
        }
        if (event.toLocationId() != null) {
            vehicle.setLocationId(event.toLocationId());
        }
        if (event.toCostCenterId() != null) {
            vehicle.setCostCenterId(event.toCostCenterId());
        }
        if (event.toDepartmentId() != null) {
            vehicle.setDepartmentId(event.toDepartmentId());
        }
        if (event.toFundSource() != null) {
            vehicle.setFundSource(event.toFundSource());
        }
        vehicleRepository.save(vehicle);
    }

    @EventListener
    public void onAssetDisposed(AssetDisposedEvent event) {
        vehicleRepository.findFirstByAssetIdAndDeletedFalse(event.assetId()).ifPresent(vehicle -> {
            vehicle.setStatus("RETIRED");
            vehicleRepository.save(vehicle);
        });
    }
}
