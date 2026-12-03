package com.edupack.fleetmanagement.services;

import com.edupack.fleetmanagement.Model.VehicleDailyLog;
import com.edupack.fleetmanagement.services.commands.CreateVehicleDailyLogCommand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface VehicleDailyLogService {

    List<VehicleDailyLog> findAll();

    Page<VehicleDailyLog> findAll(Pageable pageable, String searchQuery);

    VehicleDailyLog findById(Long id);

    VehicleDailyLog create(CreateVehicleDailyLogCommand command);

    VehicleDailyLog update(Long id, CreateVehicleDailyLogCommand command);

    void delete(Long id);
}
