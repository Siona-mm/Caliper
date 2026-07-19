package com.caliper.risk.portfolio.model;

public class RecommendationDistribution {

    private String recommendation;
    private int customerCount;

    public RecommendationDistribution(String recommendation, int customerCount) {
        this.recommendation = recommendation;
        this.customerCount = customerCount;
    }

    public String getRecommendation() {
        return recommendation;
    }

    public int getCustomerCount() {
        return customerCount;
    }
}