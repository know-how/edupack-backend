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
import java.time.YearMonth;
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
        stats.setAvailableVehicles(vehicleRepository.countByStatus("AVAILABLE"));
        stats.setInUseVehicles(vehicleRepository.countByStatus("IN_USE"));
        stats.setMaintenanceVehicles(vehicleRepository.countByStatus("MAINTENANCE"));
        stats.setPendingRequests(requestRepository.countByStatus("REQUESTED"));
        stats.setApprovedRequests(requestRepository.countByStatus("APPROVED"));

        YearMonth month = YearMonth.now();
        LocalDate start = month.atDay(1);
        LocalDate end = month.atEndOfMonth();
        stats.setCompletedRequestsThisMonth(
                logRepository.countByLogDateBetweenAndDeletedFalse(start, end));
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
