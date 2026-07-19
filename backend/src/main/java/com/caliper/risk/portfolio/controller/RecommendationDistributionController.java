package com.caliper.risk.portfolio.controller;

import com.caliper.risk.portfolio.dto.RecommendationDistributionResponse;
import com.caliper.risk.portfolio.service.RecommendationDistributionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class RecommendationDistributionController {

    private final RecommendationDistributionService recommendationDistributionService;

    public RecommendationDistributionController(RecommendationDistributionService recommendationDistributionService) {
        this.recommendationDistributionService = recommendationDistributionService;
    }

    @GetMapping("/api/risk/recommendation-distribution")
    public List<RecommendationDistributionResponse> findRecommendationDistribution() {
        return recommendationDistributionService.findRecommendationDistribution();
    }
}
