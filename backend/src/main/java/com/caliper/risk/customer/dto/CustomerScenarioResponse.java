package com.caliper.risk.customer.dto;

public class CustomerScenarioResponse {

    private String scenario;
    private double defaultProbability;
    private double pdChange;
    private String riskBand;
    private String recommendation;

    public CustomerScenarioResponse(
            String scenario,
            double defaultProbability,
            double pdChange,
            String riskBand,
            String recommendation
    ) {
        this.scenario = scenario;
        this.defaultProbability = defaultProbability;
        this.pdChange = pdChange;
        this.riskBand = riskBand;
        this.recommendation = recommendation;
    }

    public String getScenario() {
        return scenario;
    }

    public double getDefaultProbability() {
        return defaultProbability;
    }

    public double getPdChange() {
        return pdChange;
    }

    public String getRiskBand() {
        return riskBand;
    }

    public String getRecommendation() {
        return recommendation;
    }
}
