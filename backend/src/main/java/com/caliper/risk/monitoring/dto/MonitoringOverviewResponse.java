package com.caliper.risk.monitoring.dto;

import java.util.List;

public record MonitoringOverviewResponse(
        AlertSummaryResponse summary,
        List<MonitoringAlertResponse> alerts
) {
}
