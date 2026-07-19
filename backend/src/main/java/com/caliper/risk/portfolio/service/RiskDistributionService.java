package com.caliper.risk.portfolio.service;

import com.caliper.risk.portfolio.dto.RiskDistributionResponse;

import java.util.List;

public interface RiskDistributionService {

    List<RiskDistributionResponse> findDistribution();
}
