package com.caliper.risk.customer.model;

public class CustomerRiskFilter {

    private final String riskBand;
    private final String recommendation;
    private final Double minProbability;
    private final Double maxProbability;
    private final Integer minAge;
    private final Integer maxAge;
    private final Double minLimitBalance;
    private final Double maxLimitBalance;

    public CustomerRiskFilter(
            String riskBand,
            String recommendation,
            Double minProbability,
            Double maxProbability,
            Integer minAge,
            Integer maxAge,
            Double minLimitBalance,
            Double maxLimitBalance
    ) {
        this.riskBand = riskBand;
        this.recommendation = recommendation;
        this.minProbability = minProbability;
        this.maxProbability = maxProbability;
        this.minAge = minAge;
        this.maxAge = maxAge;
        this.minLimitBalance = minLimitBalance;
        this.maxLimitBalance = maxLimitBalance;
    }

    public String getRiskBand() {
        return riskBand;
    }

    public String getRecommendation() {
        return recommendation;
    }

    public Double getMinProbability() {
        return minProbability;
    }

    public Double getMaxProbability() {
        return maxProbability;
    }

    public Integer getMinAge() {
        return minAge;
    }

    public Integer getMaxAge() {
        return maxAge;
    }

    public Double getMinLimitBalance() {
        return minLimitBalance;
    }

    public Double getMaxLimitBalance() {
        return maxLimitBalance;
    }
}
