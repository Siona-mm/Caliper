package com.caliper.risk.portfolio.dto;

public class RecommendationDistributionResponse {

    private String recommendation;
    private int customerCount;

    public RecommendationDistributionResponse(String recommendation, int customerCount) {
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