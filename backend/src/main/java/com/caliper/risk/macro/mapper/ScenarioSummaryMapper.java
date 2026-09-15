package com.caliper.risk.macro.mapper;

import com.caliper.risk.macro.dto.ScenarioSummaryResponse;
import com.caliper.risk.macro.model.ScenarioSummary;

import org.springframework.stereotype.Component;

@Component
public class ScenarioSummaryMapper {

    public ScenarioSummaryResponse toResponse(ScenarioSummary summary) {
        return new ScenarioSummaryResponse(
                summary.getScenario(),
                summary.getScenarioName(),
                summary.getScenarioType(),
                summary.getMacroMultiplier(),
                summary.getLastModifiedAt(),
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
