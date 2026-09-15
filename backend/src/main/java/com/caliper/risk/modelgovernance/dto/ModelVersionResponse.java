package com.caliper.risk.modelgovernance.dto;

import java.time.LocalDateTime;

public record ModelVersionResponse(
        String version,
        String pipelineModelName,
        String pipelineStatus,
        LocalDateTime completedAt
) {
}
