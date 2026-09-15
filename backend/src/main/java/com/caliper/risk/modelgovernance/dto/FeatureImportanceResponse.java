package com.caliper.risk.modelgovernance.dto;

public record FeatureImportanceResponse(
        String feature,
        double importance
) {
}
