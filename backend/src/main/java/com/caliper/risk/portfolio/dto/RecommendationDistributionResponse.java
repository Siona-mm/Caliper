package com.caliper.risk.portfolio.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;

public class RecommendationDistributionResponse {

    private String recommendation;
    private int customerCount;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private BigDecimal percentagePointDelta;

    public RecommendationDistributionResponse(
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
