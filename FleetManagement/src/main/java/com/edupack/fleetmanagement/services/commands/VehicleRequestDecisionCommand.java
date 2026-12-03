package com.edupack.fleetmanagement.services.commands;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class VehicleRequestDecisionCommand {

    @Size(max = 500)
    private String comment;

    private Long vehicleId;

    @Size(max = 120)
    private String driverName;
}
