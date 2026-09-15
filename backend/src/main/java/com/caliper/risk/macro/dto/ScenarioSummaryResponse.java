package com.caliper.risk.macro.dto;

public class ScenarioSummaryResponse extends BasePortfolioSummaryResponse {

    private String scenario;
    private String scenarioName;
    private String scenarioType;
    private double macroMultiplier;
    private String lastModifiedAt;
    private boolean calculationPending;

    public ScenarioSummaryResponse(
            String scenario,
            String scenarioName,
            String scenarioType,
            double macroMultiplier,
            String lastModifiedAt,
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
        this(scenario, scenarioName, scenarioType, macroMultiplier, lastModifiedAt, avgDefaultProbability,
                minDefaultProbability, maxDefaultProbability, lowCount, mediumCount, highCount,
                criticalCount, approveCount, reviewCount, rejectCount, false);
    }

    public ScenarioSummaryResponse(
            String scenario, String scenarioName, String scenarioType, double macroMultiplier, String lastModifiedAt,
            double avgDefaultProbability, double minDefaultProbability, double maxDefaultProbability,
            int lowCount, int mediumCount, int highCount, int criticalCount,
            int approveCount, int reviewCount, int rejectCount, boolean calculationPending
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
        this.scenarioName = scenarioName;
        this.scenarioType = scenarioType;
        this.macroMultiplier = macroMultiplier;
        this.lastModifiedAt = lastModifiedAt;
        this.calculationPending = calculationPending;
    }

    public String getScenario() {
        return scenario;
    }

    public String getScenarioName() {
        return scenarioName;
    }

    public String getScenarioType() {
        return scenarioType;
    }

    public double getMacroMultiplier() {
        return macroMultiplier;
    }

    public String getLastModifiedAt() {
        return lastModifiedAt;
    }

    public boolean isCalculationPending() {
        return calculationPending;
    }
}
