package com.edupack.fleetmanagement.Repositories;

import com.edupack.fleetmanagement.Model.VehicleDailyLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

public interface VehicleDailyLogRepository extends JpaRepository<VehicleDailyLog, Long>, JpaSpecificationExecutor<VehicleDailyLog> {

    long countByLogDateBetweenAndDeletedFalse(LocalDate start, LocalDate end);

    @Query("SELECT COALESCE(SUM(l.distanceTravelled), 0) FROM VehicleDailyLog l WHERE l.deleted = false")
    double sumDistanceTravelled();
}
