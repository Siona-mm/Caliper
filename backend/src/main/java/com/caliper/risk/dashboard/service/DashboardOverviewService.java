package com.caliper.risk.dashboard.service;

import com.caliper.risk.dashboard.dto.DashboardOverviewResponse;

public interface DashboardOverviewService {

    DashboardOverviewResponse findDashboardOverview(
            String recommendation
    );
}
