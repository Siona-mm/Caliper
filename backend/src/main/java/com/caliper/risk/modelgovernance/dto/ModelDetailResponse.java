package com.caliper.risk.modelgovernance.dto;

import java.util.List;

public record ModelDetailResponse(
        ModelSummaryResponse summary,
        ModelPerformanceResponse performance,
        List<CalibrationPointResponse> calibration,
        List<FeatureImportanceResponse> featureImportance,
        List<ModelVersionResponse> versions
) {
}
