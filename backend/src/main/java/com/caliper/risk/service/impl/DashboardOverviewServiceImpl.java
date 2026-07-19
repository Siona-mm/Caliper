package com.caliper.risk.service.impl;

import com.caliper.risk.dto.response.DashboardOverviewResponse;
import com.caliper.risk.service.CustomerRiskPredictionService;
import com.caliper.risk.service.DashboardOverviewService;
import com.caliper.risk.service.MacroSnapshotService;
import com.caliper.risk.service.RecommendationDistributionService;
import com.caliper.risk.service.RiskDistributionService;
import com.caliper.risk.service.RiskOverviewSummaryService;
import com.caliper.risk.service.ScenarioSummaryService;
import org.springframework.stereotype.Service;

@Service
public class DashboardOverviewServiceImpl implements DashboardOverviewService {

    private final RiskOverviewSummaryService riskOverviewSummaryService;
    private final RiskDistributionService riskDistributionService;
    private final RecommendationDistributionService recommendationDistributionService;
    private final MacroSnapshotService macroSnapshotService;
    private final ScenarioSummaryService scenarioSummaryService;
    private final CustomerRiskPredictionService customerRiskPredictionService;

    public DashboardOverviewServiceImpl(
            RiskOverviewSummaryService riskOverviewSummaryService,
            RiskDistributionService riskDistributionService,
            RecommendationDistributionService recommendationDistributionService,
            MacroSnapshotService macroSnapshotService,
            ScenarioSummaryService scenarioSummaryService,
            CustomerRiskPredictionService customerRiskPredictionService
    ) {
        this.riskOverviewSummaryService = riskOverviewSummaryService;
        this.riskDistributionService = riskDistributionService;
        this.recommendationDistributionService = recommendationDistributionService;
        this.macroSnapshotService = macroSnapshotService;
        this.scenarioSummaryService = scenarioSummaryService;
        this.customerRiskPredictionService = customerRiskPredictionService;
    }

    @Override
    public DashboardOverviewResponse findDashboardOverview() {
        return new DashboardOverviewResponse(
                riskOverviewSummaryService.findOverviewSummary(),
                riskDistributionService.findDistribution(),
                recommendationDistributionService.findRecommendationDistribution(),
                macroSnapshotService.findLatest(),
                scenarioSummaryService.findAll(),
                customerRiskPredictionService.findTopRiskCustomers(10)
        );
    }
}
