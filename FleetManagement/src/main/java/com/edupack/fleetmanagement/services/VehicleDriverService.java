package com.edupack.fleetmanagement.services;

import com.edupack.fleetmanagement.Model.VehicleDriver;
import com.edupack.fleetmanagement.services.commands.CreateVehicleDriverCommand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface VehicleDriverService {

    List<VehicleDriver> findAll();

    Page<VehicleDriver> findAll(Pageable pageable, String searchQuery);

    VehicleDriver findById(Long id);

    VehicleDriver create(CreateVehicleDriverCommand command);

    VehicleDriver update(Long id, CreateVehicleDriverCommand command);

    void delete(Long id);
}
