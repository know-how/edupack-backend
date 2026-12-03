package com.edupack.fleetmanagement.services.dto;

import lombok.Data;

import java.util.Map;

@Data
public class FleetDashboardStats {

    private long totalVehicles;
    private long availableVehicles;
    private long inUseVehicles;
    private long maintenanceVehicles;
    private long pendingRequests;
    private long approvedRequests;
    private long completedRequestsThisMonth;
    private double totalMileage;
    private Map<String, Long> vehiclesByType;
}
