package com.edupack.fleetmanagement.Repositories;

import com.edupack.fleetmanagement.Model.VehicleRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Date;
import java.util.List;
import java.util.Optional;

public interface VehicleRequestRepository extends JpaRepository<VehicleRequest, Long>, JpaSpecificationExecutor<VehicleRequest> {

    Optional<VehicleRequest> findByIdAndDeletedFalse(Long id);

    boolean existsByVehicle_IdAndDeletedFalse(Long vehicleId);

    Optional<VehicleRequest> findByRequestReferenceIgnoreCase(String requestReference);

    List<VehicleRequest> findByStatus(String status);

    long countByStatus(String status);

    long countByStatusAndDeletedFalse(String status);

    long countByStatusAndCreatedDateBetweenAndDeletedFalse(String status, Date start, Date end);
}
