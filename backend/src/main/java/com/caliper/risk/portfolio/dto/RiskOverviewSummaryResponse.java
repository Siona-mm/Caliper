package com.caliper.risk.portfolio.dto;

public class RiskOverviewSummaryResponse {

    private int totalCustomers;
    private double avgMacroAdjustedDefaultProbability;
    private int criticalCustomers;
    private int approveCount;
    private int reviewCount;
    private int rejectCount;

    public RiskOverviewSummaryResponse(
            int totalCustomers,
            double avgMacroAdjustedDefaultProbability,
            int criticalCustomers,
            int approveCount,
            int reviewCount,
            int rejectCount
    ) {
        this.totalCustomers = totalCustomers;
        this.avgMacroAdjustedDefaultProbability = avgMacroAdjustedDefaultProbability;
        this.criticalCustomers = criticalCustomers;
        this.approveCount = approveCount;
        this.reviewCount = reviewCount;
        this.rejectCount = rejectCount;
    }

    public int getTotalCustomers() {
        return totalCustomers;
    }

    public double getAvgMacroAdjustedDefaultProbability() {
        return avgMacroAdjustedDefaultProbability;
    }

    public int getCriticalCustomers() {
        return criticalCustomers;
    }

    public int getApproveCount() {
        return approveCount;
    }

    public int getReviewCount() {
        return reviewCount;
    }

    public int getRejectCount() {
        return rejectCount;
    }
}