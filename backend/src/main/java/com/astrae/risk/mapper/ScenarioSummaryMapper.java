package com.astrae.risk.mapper;

import com.astrae.risk.dto.response.ScenarioSummaryResponse;
import com.astrae.risk.model.ScenarioSummary;

public class ScenarioSummaryMapper {

    public ScenarioSummaryResponse toResponse(ScenarioSummary summary) {
        return new ScenarioSummaryResponse(
                summary.getScenario(),
                summary.getAvgDefaultProbability(),
                summary.getMinDefaultProbability(),
                summary.getMaxDefaultProbability(),
                summary.getLowCount(),
                summary.getMediumCount(),
                summary.getHighCount(),
                summary.getCriticalCount(),
                summary.getApproveCount(),
                summary.getReviewCount(),
                summary.getRejectCount()
        );
    }
}
