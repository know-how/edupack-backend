package com.edupack.fleetmanagement.Repositories;

import com.edupack.fleetmanagement.Model.VehicleDailyLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface VehicleDailyLogRepository extends JpaRepository<VehicleDailyLog, Long>, JpaSpecificationExecutor<VehicleDailyLog> {

    Optional<VehicleDailyLog> findByIdAndDeletedFalse(Long id);

    boolean existsByVehicle_IdAndDeletedFalse(Long vehicleId);

    long countByLogDateBetweenAndDeletedFalse(LocalDate start, LocalDate end);

    @Query("SELECT COALESCE(SUM(l.distanceTravelled), 0) FROM VehicleDailyLog l WHERE l.deleted = false")
    double sumDistanceTravelled();
}
