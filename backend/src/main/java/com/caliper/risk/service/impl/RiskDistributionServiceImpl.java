package com.caliper.risk.service.impl;

import com.caliper.risk.dto.response.RiskDistributionResponse;
import com.caliper.risk.mapper.RiskDistributionMapper;
import com.caliper.risk.repository.RiskDistributionRepository;
import com.caliper.risk.service.RiskDistributionService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RiskDistributionServiceImpl implements RiskDistributionService {

    private final RiskDistributionRepository riskDistributionRepository;
    private final RiskDistributionMapper riskDistributionMapper;

    public RiskDistributionServiceImpl(
            RiskDistributionRepository riskDistributionRepository,
            RiskDistributionMapper riskDistributionMapper
    ) {
        this.riskDistributionRepository = riskDistributionRepository;
        this.riskDistributionMapper = riskDistributionMapper;
    }

    @Override
    public List<RiskDistributionResponse> findDistribution() {
        return riskDistributionRepository.findDistribution()
                .stream()
                .map(riskDistributionMapper::toResponse)
                .toList();
    }
}
