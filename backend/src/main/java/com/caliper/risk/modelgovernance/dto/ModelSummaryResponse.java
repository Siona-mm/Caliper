package com.caliper.risk.modelgovernance.dto;

import java.time.LocalDateTime;

public record ModelSummaryResponse(
        String modelId,
        String modelName,
        String version,
        String status,
        double auc,
        Double ksStatistic,
        LocalDateTime lastValidatedAt,
        Double populationStabilityIndex
) {
}
