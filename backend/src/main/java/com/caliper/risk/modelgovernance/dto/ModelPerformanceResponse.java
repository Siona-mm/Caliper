package com.caliper.risk.modelgovernance.dto;

public record ModelPerformanceResponse(
        double rocAuc,
        double averagePrecision,
        double accuracy,
        double precision,
        double recall,
        double f1,
        double decisionThreshold,
        double crossValidatedRocAuc,
        double crossValidatedRocAucStd,
        double brierScore,
        double expectedCalibrationError
) {
}
