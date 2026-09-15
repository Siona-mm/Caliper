package com.caliper.risk.portfolio.mapper;

import com.caliper.risk.portfolio.dto.RecommendationDistributionResponse;
import com.caliper.risk.portfolio.model.RecommendationDistribution;

import org.springframework.stereotype.Component;

@Component
public class RecommendationDistributionMapper {
    public RecommendationDistributionResponse toResponse(RecommendationDistribution distribution) {
        return new RecommendationDistributionResponse(
                distribution.getRecommendation(),
                distribution.getCustomerCount(),
                distribution.getPercentagePointDelta()
        );
    }
}
