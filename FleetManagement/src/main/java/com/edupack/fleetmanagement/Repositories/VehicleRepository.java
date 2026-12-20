package com.edupack.fleetmanagement.Repositories;

import com.edupack.fleetmanagement.Model.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface VehicleRepository extends JpaRepository<Vehicle, Long>, JpaSpecificationExecutor<Vehicle> {

    Optional<Vehicle> findByIdAndDeletedFalse(Long id);

    Optional<Vehicle> findByRegistrationNumberIgnoreCase(String registrationNumber);

    List<Vehicle> findByStatus(String status);

    List<Vehicle> findByStatusAndDeletedFalse(String status);

    long countByStatus(String status);

    long countByStatusAndDeletedFalse(String status);

    long countByDeletedFalse();

    Optional<Vehicle> findFirstByAssetIdAndDeletedFalse(Long assetId);

    boolean existsByAssetIdAndDeletedFalse(Long assetId);

    boolean existsByAssetIdAndDeletedFalseAndIdNot(Long assetId, Long id);
}
