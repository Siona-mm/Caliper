package com.caliper.risk.dashboard.dto;

import com.caliper.risk.customer.dto.CustomerRiskPredictionResponse;
import com.caliper.risk.macro.dto.MacroSnapshotResponse;
import com.caliper.risk.macro.dto.ScenarioSummaryResponse;
import com.caliper.risk.portfolio.dto.RecommendationDistributionResponse;
import com.caliper.risk.portfolio.dto.RiskDistributionResponse;
import com.caliper.risk.portfolio.dto.RiskOverviewSummaryResponse;

import java.util.List;

public class DashboardOverviewResponse {

    private RiskOverviewSummaryResponse overview;
    private List<RiskDistributionResponse> riskDistribution;
    private List<RecommendationDistributionResponse> recommendationDistribution;
    private MacroSnapshotResponse macroSnapshot;
    private List<ScenarioSummaryResponse> macroScenarios;
    private List<CustomerRiskPredictionResponse> topRiskCustomers;
    private DashboardFilterContextResponse filterContext;

    public DashboardOverviewResponse(
            RiskOverviewSummaryResponse overview,
            List<RiskDistributionResponse> riskDistribution,
            List<RecommendationDistributionResponse> recommendationDistribution,
            MacroSnapshotResponse macroSnapshot,
            List<ScenarioSummaryResponse> macroScenarios,
            List<CustomerRiskPredictionResponse> topRiskCustomers,
            DashboardFilterContextResponse filterContext
    ) {
        this.overview = overview;
        this.riskDistribution = riskDistribution;
        this.recommendationDistribution = recommendationDistribution;
        this.macroSnapshot = macroSnapshot;
        this.macroScenarios = macroScenarios;
        this.topRiskCustomers = topRiskCustomers;
        this.filterContext = filterContext;
    }

    public RiskOverviewSummaryResponse getOverview() {
        return overview;
    }

    public List<RiskDistributionResponse> getRiskDistribution() {
        return riskDistribution;
    }

    public List<RecommendationDistributionResponse> getRecommendationDistribution() {
        return recommendationDistribution;
    }

    public MacroSnapshotResponse getMacroSnapshot() {
        return macroSnapshot;
    }

    public List<ScenarioSummaryResponse> getMacroScenarios() {
        return macroScenarios;
    }

    public List<CustomerRiskPredictionResponse> getTopRiskCustomers() {
        return topRiskCustomers;
    }

    public DashboardFilterContextResponse getFilterContext() {
        return filterContext;
    }
}
