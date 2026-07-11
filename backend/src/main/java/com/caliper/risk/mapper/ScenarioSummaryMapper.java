package com.caliper.risk.mapper;

import com.caliper.risk.dto.response.ScenarioSummaryResponse;
import com.caliper.risk.model.ScenarioSummary;

import org.springframework.stereotype.Component;

@Component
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
