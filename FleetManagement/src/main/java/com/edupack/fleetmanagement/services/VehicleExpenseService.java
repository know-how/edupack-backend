package com.edupack.fleetmanagement.services;

import com.edupack.fleetmanagement.Model.VehicleExpense;
import com.edupack.fleetmanagement.services.commands.CreateVehicleExpenseCommand;
import com.edupack.fleetmanagement.services.dto.VehicleExpenseSummary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface VehicleExpenseService {

    List<VehicleExpense> findAll();

    Page<VehicleExpense> findAll(Pageable pageable, String searchQuery);

    VehicleExpense findById(Long id);

    List<VehicleExpense> findByVehicle(Long vehicleId);

    VehicleExpenseSummary getSummary();

    VehicleExpense create(CreateVehicleExpenseCommand command);

    VehicleExpense update(Long id, CreateVehicleExpenseCommand command);

    void delete(Long id);
}
