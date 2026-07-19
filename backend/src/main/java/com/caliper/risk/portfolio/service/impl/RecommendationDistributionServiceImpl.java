package com.caliper.risk.portfolio.service.impl;

import com.caliper.risk.portfolio.dto.RecommendationDistributionResponse;
import com.caliper.risk.portfolio.mapper.RecommendationDistributionMapper;
import com.caliper.risk.portfolio.repository.RecommendationDistributionRepository;
import com.caliper.risk.portfolio.service.RecommendationDistributionService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RecommendationDistributionServiceImpl implements RecommendationDistributionService {

    private final RecommendationDistributionRepository recommendationDistributionRepository;
    private final RecommendationDistributionMapper recommendationDistributionMapper;

    public RecommendationDistributionServiceImpl(
            RecommendationDistributionRepository recommendationDistributionRepository,
            RecommendationDistributionMapper recommendationDistributionMapper
    ) {
        this.recommendationDistributionRepository = recommendationDistributionRepository;
        this.recommendationDistributionMapper = recommendationDistributionMapper;
    }

    @Override
    public List<RecommendationDistributionResponse> findRecommendationDistribution() {
        return recommendationDistributionRepository.findRecommendationDistribution()
                .stream()
                .map(recommendationDistributionMapper::toResponse)
                .toList();
    }
}
