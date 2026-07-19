package com.caliper.risk.portfolio.service;

import com.caliper.risk.portfolio.dto.RecommendationDistributionResponse;

import java.util.List;

public interface RecommendationDistributionService {

    List<RecommendationDistributionResponse> findRecommendationDistribution();
}
