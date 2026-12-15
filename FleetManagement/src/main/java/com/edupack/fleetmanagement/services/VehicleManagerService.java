package com.edupack.fleetmanagement.services;

import com.edupack.fleetmanagement.Model.VehicleManagerDetail;
import com.edupack.fleetmanagement.services.commands.CreateVehicleManagerCommand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface VehicleManagerService {

    List<VehicleManagerDetail> findAll();

    Page<VehicleManagerDetail> findAll(Pageable pageable, String searchQuery);

    VehicleManagerDetail findById(Long id);

    VehicleManagerDetail create(CreateVehicleManagerCommand command);

    VehicleManagerDetail update(Long id, CreateVehicleManagerCommand command);

    void delete(Long id);
}
