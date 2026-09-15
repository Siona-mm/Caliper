package com.caliper.risk.macro.model;

public class ScenarioSummary {

    private String scenario;
    private String scenarioName;
    private String scenarioType;
    private double macroMultiplier;
    private String lastModifiedAt;

    private double avgDefaultProbability;
    private double minDefaultProbability;
    private double maxDefaultProbability;

    private int lowCount;
    private int mediumCount;
    private int highCount;
    private int criticalCount;

    private int approveCount;
    private int reviewCount;
    private int rejectCount;

    public ScenarioSummary(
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
        this(
                scenario,
                defaultScenarioName(scenario),
                "system_default",
                defaultMacroMultiplier(scenario),
                null,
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
    }

    public ScenarioSummary(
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
        this.scenario = scenario;
        this.scenarioName = scenarioName;
        this.scenarioType = scenarioType;
        this.macroMultiplier = macroMultiplier;
        this.lastModifiedAt = lastModifiedAt;
        this.avgDefaultProbability = avgDefaultProbability;
        this.minDefaultProbability = minDefaultProbability;
        this.maxDefaultProbability = maxDefaultProbability;
        this.lowCount = lowCount;
        this.mediumCount = mediumCount;
        this.highCount = highCount;
        this.criticalCount = criticalCount;
        this.approveCount = approveCount;
        this.reviewCount = reviewCount;
        this.rejectCount = rejectCount;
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

    private static String defaultScenarioName(String scenario) {
        return switch (scenario) {
            case "current_macro" -> "Current Macro";
            case "baseline" -> "Baseline";
            case "recovery" -> "Recovery";
            case "mild_stress" -> "Mild Stress";
            case "severe_stress" -> "Severe Stress";
            default -> scenario;
        };
    }

    private static double defaultMacroMultiplier(String scenario) {
        return switch (scenario) {
            case "recovery" -> 0.90;
            case "mild_stress" -> 1.20;
            case "severe_stress" -> 1.50;
            default -> 1.00;
        };
    }

    public double getAvgDefaultProbability() {
        return avgDefaultProbability;
    }

    public double getMinDefaultProbability() {
        return minDefaultProbability;
    }

    public double getMaxDefaultProbability() {
        return maxDefaultProbability;
    }

    public int getLowCount() {
        return lowCount;
    }

    public int getMediumCount() {
        return mediumCount;
    }

    public int getHighCount() {
        return highCount;
    }

    public int getCriticalCount() {
        return criticalCount;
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
