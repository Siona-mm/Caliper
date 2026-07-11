package com.caliper.risk.dto.response;

public class ScenarioSummaryResponse extends BasePortfolioSummaryResponse {

    private String scenario;

    public ScenarioSummaryResponse(
            String scenario,
            double avgDefaultProbability,
            double minDefaultProbability,
            double maxDefaultProbability,
            int lowCount,
            int mediumCount,
            int highCount,
            int criticalCount,
            int approveCount,
            int reviewCount,
            int rejectCount
    ) {
        super(
                avgDefaultProbability,
                minDefaultProbability,
                maxDefaultProbability,
                lowCount,
                mediumCount,
                highCount,
                criticalCount,
                approveCount,
                reviewCount,
                rejectCount
        );
        this.scenario = scenario;
    }

    public String getScenario() {
        return scenario;
    }
}