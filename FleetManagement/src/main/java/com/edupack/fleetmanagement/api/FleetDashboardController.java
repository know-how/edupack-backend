package com.edupack.fleetmanagement.api;

import com.edupack.fleetmanagement.services.FleetDashboardService;
import com.edupack.fleetmanagement.services.dto.FleetDashboardStats;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/fleet/dashboard")
@RequiredArgsConstructor
public class FleetDashboardController {

    private final FleetDashboardService dashboardService;

    @GetMapping({"/stats", ""})
    public ResponseEntity<FleetDashboardStats> getStats() {
        return ResponseEntity.ok(dashboardService.getStats());
    }
}
