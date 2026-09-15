package com.caliper.risk.modelgovernance.dto;

public record CalibrationPointResponse(
        int binIndex,
        int sampleCount,
        double meanPredictedProbability,
        double actualDefaultRate
) {
}
