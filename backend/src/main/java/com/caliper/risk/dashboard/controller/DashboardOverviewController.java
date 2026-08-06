package com.caliper.risk.dashboard.controller;

import com.caliper.risk.dashboard.dto.DashboardOverviewResponse;
import com.caliper.risk.dashboard.service.DashboardOverviewService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DashboardOverviewController {

    private final DashboardOverviewService dashboardOverviewService;

    public DashboardOverviewController(
            DashboardOverviewService dashboardOverviewService
    ) {
        this.dashboardOverviewService = dashboardOverviewService;
    }

    @GetMapping("/api/dashboard/overview")
    public DashboardOverviewResponse findDashboardOverview(
            @RequestParam(required = false) String recommendation
    ) {
        return dashboardOverviewService.findDashboardOverview(
                recommendation
        );
    }
}
