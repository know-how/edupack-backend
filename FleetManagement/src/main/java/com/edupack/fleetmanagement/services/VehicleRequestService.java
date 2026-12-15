package com.edupack.fleetmanagement.services;

import com.edupack.fleetmanagement.Model.VehicleRequest;
import com.edupack.fleetmanagement.services.commands.CreateVehicleRequestCommand;
import com.edupack.fleetmanagement.services.commands.VehicleRequestDecisionCommand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface VehicleRequestService {

    List<VehicleRequest> findAll();

    Page<VehicleRequest> findAll(Pageable pageable, String searchQuery);

    VehicleRequest findById(Long id);

    VehicleRequest create(CreateVehicleRequestCommand command);

    VehicleRequest update(Long id, CreateVehicleRequestCommand command);

    VehicleRequest approve(Long id, String comment);

    VehicleRequest reject(Long id, String comment);

    VehicleRequest assign(Long id, VehicleRequestDecisionCommand command);

    VehicleRequest complete(Long id);

    VehicleRequest complete(Long id, Double startOdometer, Double endOdometer);

    VehicleRequest cancel(Long id);

    void delete(Long id);
}
