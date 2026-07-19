package com.caliper.risk.controller;

import com.caliper.risk.dto.response.RiskDistributionResponse;
import com.caliper.risk.service.RiskDistributionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class RiskDistributionController {

    private final RiskDistributionService riskDistributionService;

    public RiskDistributionController(RiskDistributionService riskDistributionService) {
        this.riskDistributionService = riskDistributionService;
    }

    @GetMapping("/api/risk/distribution")
    public List<RiskDistributionResponse> findDistribution() {
        return riskDistributionService.findDistribution();
    }
}
