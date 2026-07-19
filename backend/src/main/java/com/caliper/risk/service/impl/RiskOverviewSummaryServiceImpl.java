package com.caliper.risk.service.impl;

import com.caliper.risk.dto.response.RiskOverviewSummaryResponse;
import com.caliper.risk.mapper.RiskOverviewSummaryMapper;
import com.caliper.risk.repository.RiskOverviewSummaryRepository;
import com.caliper.risk.service.RiskOverviewSummaryService;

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
