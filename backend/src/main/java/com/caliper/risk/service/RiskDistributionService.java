package com.caliper.risk.service;

import com.caliper.risk.dto.response.RiskDistributionResponse;

import java.util.List;

public interface RiskDistributionService {

    List<RiskDistributionResponse> findDistribution();
}
