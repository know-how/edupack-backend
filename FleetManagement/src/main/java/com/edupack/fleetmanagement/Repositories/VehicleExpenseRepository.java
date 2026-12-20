package com.edupack.fleetmanagement.Repositories;

import com.edupack.fleetmanagement.Model.VehicleExpense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface VehicleExpenseRepository extends JpaRepository<VehicleExpense, Long>, JpaSpecificationExecutor<VehicleExpense> {

    Optional<VehicleExpense> findByIdAndDeletedFalse(Long id);

    boolean existsByVehicle_IdAndDeletedFalse(Long vehicleId);

    List<VehicleExpense> findByVehicleIdAndDeletedFalse(Long vehicleId);

    long countByDeletedFalse();

    @Query("SELECT COALESCE(SUM(e.expenseCost), 0) FROM VehicleExpense e WHERE e.deleted = false")
    BigDecimal sumExpenseCost();
}
