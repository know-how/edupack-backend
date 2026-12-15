package com.edupack.fleetmanagement.services;

import com.edupack.fleetmanagement.Model.CurrentVehicleLicense;
import com.edupack.fleetmanagement.services.commands.CreateVehicleLicenseCommand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface VehicleLicenseService {

    List<CurrentVehicleLicense> findAll();

    Page<CurrentVehicleLicense> findAll(Pageable pageable, String searchQuery);

    CurrentVehicleLicense findById(Long id);

    List<CurrentVehicleLicense> findExpiring(int days);

    CurrentVehicleLicense create(CreateVehicleLicenseCommand command);

    CurrentVehicleLicense update(Long id, CreateVehicleLicenseCommand command);

    void delete(Long id);
}
