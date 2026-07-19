package com.caliper.risk.portfolio.service.impl;

import com.caliper.risk.portfolio.dto.RiskOverviewSummaryResponse;
import com.caliper.risk.portfolio.mapper.RiskOverviewSummaryMapper;
import com.caliper.risk.portfolio.repository.RiskOverviewSummaryRepository;
import com.caliper.risk.portfolio.service.RiskOverviewSummaryService;

import org.springframework.stereotype.Service;

@Service
public class RiskOverviewSummaryServiceImpl implements RiskOverviewSummaryService {

    private final RiskOverviewSummaryRepository riskOverviewSummaryRepository;
    private final RiskOverviewSummaryMapper riskOverviewSummaryMapper;

    public RiskOverviewSummaryServiceImpl(
            RiskOverviewSummaryRepository riskOverviewSummaryRepository,
            RiskOverviewSummaryMapper riskOverviewSummaryMapper
    ) {
        this.riskOverviewSummaryRepository = riskOverviewSummaryRepository;
        this.riskOverviewSummaryMapper = riskOverviewSummaryMapper;
    }

    @Override
    public RiskOverviewSummaryResponse findOverviewSummary() {
        return riskOverviewSummaryMapper.toResponse(
                riskOverviewSummaryRepository.findOverviewSummary()
        );
    }
}
