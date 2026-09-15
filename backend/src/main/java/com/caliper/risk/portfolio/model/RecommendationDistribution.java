package com.caliper.risk.portfolio.model;

import java.math.BigDecimal;

public class RecommendationDistribution {

    private String recommendation;
    private int customerCount;
    private BigDecimal percentagePointDelta;

    public RecommendationDistribution(
            String recommendation,
            int customerCount,
            BigDecimal percentagePointDelta
    ) {
        this.recommendation = recommendation;
        this.customerCount = customerCount;
        this.percentagePointDelta = percentagePointDelta;
    }

    public String getRecommendation() {
        return recommendation;
    }

    public int getCustomerCount() {
        return customerCount;
    }

    public BigDecimal getPercentagePointDelta() {
        return percentagePointDelta;
    }
}
