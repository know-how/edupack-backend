package com.edupack.fleetmanagement.services.commands;

import lombok.Data;

@Data
public class CompleteVehicleRequestCommand {

    private Double tripStartOdometer;

    private Double tripEndOdometer;
}
