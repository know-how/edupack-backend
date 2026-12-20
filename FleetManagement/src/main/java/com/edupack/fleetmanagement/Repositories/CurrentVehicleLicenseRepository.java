package com.edupack.fleetmanagement.Repositories;

import com.edupack.fleetmanagement.Model.CurrentVehicleLicense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDate;
import java.util.List;

public interface CurrentVehicleLicenseRepository
        extends JpaRepository<CurrentVehicleLicense, Long>, JpaSpecificationExecutor<CurrentVehicleLicense> {

    List<CurrentVehicleLicense> findByValidUntilBetweenAndVehicleDeletedFalseOrderByValidUntilAsc(
            LocalDate start, LocalDate end);

    List<CurrentVehicleLicense> findByVehicleIdAndDeletedFalse(Long vehicleId);

    boolean existsByVehicle_IdAndDeletedFalse(Long vehicleId);
}
