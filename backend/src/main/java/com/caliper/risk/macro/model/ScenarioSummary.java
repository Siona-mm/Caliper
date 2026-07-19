package com.caliper.risk.macro.model;

public class ScenarioSummary {

    private String scenario;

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
        this.scenario = scenario;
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