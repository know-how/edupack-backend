package com.edupack.fleetmanagement.services;

import com.edupack.fleetmanagement.Model.Vehicle;
import com.edupack.fleetmanagement.services.commands.CreateVehicleCommand;
import com.edupack.fleetmanagement.services.dto.VehicleMaintenanceScheduleItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface VehicleService {

    List<Vehicle> findAll();

    Page<Vehicle> findAll(Pageable pageable, String searchQuery);

    Vehicle findById(Long id);

    Vehicle create(CreateVehicleCommand command);

    Vehicle update(Long id, CreateVehicleCommand command);

    void delete(Long id);

    /**
     * Maintenance scheduler: vehicles whose license or insurance expires within
     * the given number of days (default 30), one row per expiring document.
     */
    List<VehicleMaintenanceScheduleItem> getMaintenanceSchedule(int days);
}
