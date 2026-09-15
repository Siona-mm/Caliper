package com.caliper.risk.monitoring.dto;

import java.time.LocalDateTime;

public record MonitoringAlertResponse(
        long alertId,
        String severity,
        String title,
        String description,
        String status,
        String sourceType,
        String sourceId,
        LocalDateTime detectedAt,
        LocalDateTime acknowledgedAt,
        String acknowledgedBy
) {
}
