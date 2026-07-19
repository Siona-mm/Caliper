package com.caliper.risk.controller;

import com.caliper.risk.dto.response.RiskOverviewSummaryResponse;
import com.caliper.risk.service.RiskOverviewSummaryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RiskOverviewSummaryController {

    private final RiskOverviewSummaryService riskOverviewSummaryService;

    public RiskOverviewSummaryController(RiskOverviewSummaryService riskOverviewSummaryService) {
        this.riskOverviewSummaryService = riskOverviewSummaryService;
    }

    @GetMapping("/api/risk/overview")
    public RiskOverviewSummaryResponse findOverviewSummary() {
        return riskOverviewSummaryService.findOverviewSummary();
    }
}
