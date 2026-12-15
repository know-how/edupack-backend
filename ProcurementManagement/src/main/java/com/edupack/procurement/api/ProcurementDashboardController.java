package com.edupack.procurement.api;

import com.edupack.procurement.services.ProcurementDashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Procurement")
@RequestMapping("/v1/procurement")
@RequiredArgsConstructor
public class ProcurementDashboardController {

    private final ProcurementDashboardService dashboardService;

    @GetMapping("/dashboard")
    @Operation(summary = "Procurement dashboard counts")
    public ProcurementDashboardService.DashboardSummary dashboard() {
        return dashboardService.summary();
    }
}
