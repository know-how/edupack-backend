package com.edupack.fleetmanagement.Repositories;

import com.edupack.fleetmanagement.Model.VehicleDriver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface VehicleDriverRepository extends JpaRepository<VehicleDriver, Long>, JpaSpecificationExecutor<VehicleDriver> {

    Optional<VehicleDriver> findByIdAndDeletedFalse(Long id);

    Optional<VehicleDriver> findByLicenseNumberIgnoreCaseAndDeletedFalse(String licenseNumber);
}
