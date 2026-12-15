package com.edupack.admission.api;

import com.edupack.admission.services.AdmissionDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admissions/dashboard")
@RequiredArgsConstructor
public class AdmissionDashboardController {

    private final AdmissionDashboardService dashboardService;

    @GetMapping("/metrics")
    public AdmissionDashboardService.DashboardMetrics metrics() {
        return dashboardService.metrics();
    }

    @GetMapping("/funnel")
    public List<AdmissionDashboardService.FunnelStage> funnel() {
        return dashboardService.funnel();
    }

    @GetMapping("/activity")
    public List<AdmissionDashboardService.ActivityItem> activity() {
        return dashboardService.activity();
    }

    @GetMapping("/trend")
    public List<AdmissionDashboardService.TrendPoint> trend() {
        return dashboardService.trend();
    }
}
