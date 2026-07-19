package com.caliper.risk.mapper;

import com.caliper.risk.dto.response.RecommendationDistributionResponse;
import com.caliper.risk.model.RecommendationDistribution;

import org.springframework.stereotype.Component;

@Component
public class RecommendationDistributionMapper {
    public RecommendationDistributionResponse toResponse(RecommendationDistribution distribution) {
        return new RecommendationDistributionResponse(
                distribution.getRecommendation(),
                distribution.getCustomerCount()
        );
    }
}