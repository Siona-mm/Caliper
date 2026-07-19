package com.caliper.risk.portfolio.mapper;

import com.caliper.risk.portfolio.dto.RiskOverviewSummaryResponse;
import com.caliper.risk.portfolio.model.RiskOverviewSummary;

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
