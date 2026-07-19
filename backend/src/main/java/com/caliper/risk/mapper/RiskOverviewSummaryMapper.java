package com.caliper.risk.mapper;

import com.caliper.risk.dto.response.RiskOverviewSummaryResponse;
import com.caliper.risk.model.RiskOverviewSummary;

import org.springframework.stereotype.Component;

@Component
public class RiskOverviewSummaryMapper {

    public RiskOverviewSummaryResponse toResponse(RiskOverviewSummary summary) {
        return new RiskOverviewSummaryResponse(
                summary.getTotalCustomers(),
                summary.getAvgMacroAdjustedDefaultProbability(),
                summary.getCriticalCustomers(),
                summary.getApproveCount(),
                summary.getReviewCount(),
                summary.getRejectCount()
        );
    }
}
