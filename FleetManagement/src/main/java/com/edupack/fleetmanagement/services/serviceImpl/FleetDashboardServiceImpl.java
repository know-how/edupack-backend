package com.edupack.fleetmanagement.services.serviceImpl;

import com.edupack.fleetmanagement.Model.Vehicle;
import com.edupack.fleetmanagement.Repositories.VehicleDailyLogRepository;
import com.edupack.fleetmanagement.Repositories.VehicleRepository;
import com.edupack.fleetmanagement.Repositories.VehicleRequestRepository;
import com.edupack.fleetmanagement.services.FleetDashboardService;
import com.edupack.fleetmanagement.services.dto.FleetDashboardStats;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FleetDashboardServiceImpl implements FleetDashboardService {

    private final VehicleRepository vehicleRepository;
    private final VehicleRequestRepository requestRepository;
    private final VehicleDailyLogRepository logRepository;

    @Override
    public FleetDashboardStats getStats() {
        FleetDashboardStats stats = new FleetDashboardStats();

        stats.setTotalVehicles(vehicleRepository.countByDeletedFalse());
        stats.setAvailableVehicles(vehicleRepository.countByStatusAndDeletedFalse("AVAILABLE"));
        stats.setInUseVehicles(vehicleRepository.countByStatusAndDeletedFalse("IN_USE"));
        stats.setMaintenanceVehicles(vehicleRepository.countByStatusAndDeletedFalse("MAINTENANCE"));
        stats.setPendingRequests(requestRepository.countByStatusAndDeletedFalse("REQUESTED"));
        stats.setApprovedRequests(requestRepository.countByStatusAndDeletedFalse("APPROVED"));

        LocalDate startOfMonth = LocalDate.now().withDayOfMonth(1);
        Date monthStart = Date.from(startOfMonth.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date now = new Date();
        stats.setCompletedRequestsThisMonth(
                requestRepository.countByStatusAndCreatedDateBetweenAndDeletedFalse(
                        "COMPLETED", monthStart, now));
        stats.setTotalMileage(logRepository.sumDistanceTravelled());

        List<Vehicle> vehicles = vehicleRepository.findAll(
                (root, query, cb) -> cb.isFalse(root.get("deleted")));
        stats.setVehiclesByType(vehicles.stream()
                .collect(Collectors.groupingBy(
                        v -> v.getVehicleType() == null ? "OTHER" : v.getVehicleType(),
                        Collectors.counting())));

        return stats;
    }
}
