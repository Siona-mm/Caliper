package com.caliper.risk.monitoring.dto;

public record AlertSummaryResponse(
        int critical,
        int warning,
        int info
) {
}
