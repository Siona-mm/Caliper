package com.caliper.risk.service;

import com.caliper.risk.dto.response.RecommendationDistributionResponse;

import java.util.List;

public interface RecommendationDistributionService {

    List<RecommendationDistributionResponse> findRecommendationDistribution();
}
