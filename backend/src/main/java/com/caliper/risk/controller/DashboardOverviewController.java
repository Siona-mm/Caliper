package com.caliper.risk.controller;

import com.caliper.risk.dto.response.DashboardOverviewResponse;
import com.caliper.risk.service.DashboardOverviewService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DashboardOverviewController {

    private final DashboardOverviewService dashboardOverviewService;

    public DashboardOverviewController(DashboardOverviewService dashboardOverviewService) {
        this.dashboardOverviewService = dashboardOverviewService;
    }

    @GetMapping("/api/dashboard/overview")
    public DashboardOverviewResponse findDashboardOverview() {
        return dashboardOverviewService.findDashboardOverview();
    }
}