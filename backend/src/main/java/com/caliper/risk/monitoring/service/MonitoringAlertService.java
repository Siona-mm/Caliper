package com.caliper.risk.monitoring.service;

import com.caliper.risk.monitoring.dto.MonitoringAlertResponse;
import com.caliper.risk.monitoring.dto.MonitoringOverviewResponse;

public interface MonitoringAlertService {
    MonitoringOverviewResponse overview(String severity);
    MonitoringAlertResponse acknowledge(long alertId, String email);
}
