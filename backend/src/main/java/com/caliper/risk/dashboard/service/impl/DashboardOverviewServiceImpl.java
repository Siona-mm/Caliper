package com.caliper.risk.dashboard.service.impl;

import com.caliper.risk.customer.exception.InvalidCustomerFilterException;
import com.caliper.risk.customer.model.CustomerRiskFilter;
import com.caliper.risk.customer.service.CustomerRiskPredictionService;
import com.caliper.risk.dashboard.dto.DashboardFilterContextResponse;
import com.caliper.risk.dashboard.dto.DashboardOverviewResponse;
import com.caliper.risk.dashboard.repository.DashboardOverviewRepository;
import com.caliper.risk.dashboard.service.DashboardOverviewService;
import com.caliper.risk.macro.mapper.ScenarioSummaryMapper;
import com.caliper.risk.macro.service.MacroSnapshotService;
import com.caliper.risk.portfolio.dto.RiskOverviewSummaryResponse;
import com.caliper.risk.portfolio.service.RecommendationDistributionService;
import com.caliper.risk.portfolio.service.RiskDistributionService;
import com.caliper.risk.portfolio.service.RiskOverviewSummaryService;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class DashboardOverviewServiceImpl implements DashboardOverviewService {

    private final RiskOverviewSummaryService riskOverviewSummaryService;
    private final RiskDistributionService riskDistributionService;
    private final RecommendationDistributionService recommendationDistributionService;
    private final MacroSnapshotService macroSnapshotService;
    private final CustomerRiskPredictionService customerRiskPredictionService;
    private final DashboardOverviewRepository dashboardOverviewRepository;
    private final ScenarioSummaryMapper scenarioSummaryMapper;

    public DashboardOverviewServiceImpl(
            RiskOverviewSummaryService riskOverviewSummaryService,
            RiskDistributionService riskDistributionService,
            RecommendationDistributionService recommendationDistributionService,
            MacroSnapshotService macroSnapshotService,
            CustomerRiskPredictionService customerRiskPredictionService,
            DashboardOverviewRepository dashboardOverviewRepository,
            ScenarioSummaryMapper scenarioSummaryMapper
    ) {
        this.riskOverviewSummaryService = riskOverviewSummaryService;
        this.riskDistributionService = riskDistributionService;
        this.recommendationDistributionService = recommendationDistributionService;
        this.macroSnapshotService = macroSnapshotService;
        this.customerRiskPredictionService = customerRiskPredictionService;
        this.dashboardOverviewRepository = dashboardOverviewRepository;
        this.scenarioSummaryMapper = scenarioSummaryMapper;
    }

    @Override
    public DashboardOverviewResponse findDashboardOverview(
            String recommendation
    ) {
        String normalizedRecommendation =
                normalizeRecommendation(recommendation);
        RiskOverviewSummaryResponse overview =
                riskOverviewSummaryService.findOverviewSummary();
        DashboardFilterContextResponse filterContext =
                createFilterContext(
                        normalizedRecommendation,
                        overview
                );

        return new DashboardOverviewResponse(
                overview,
                riskDistributionService.findDistribution(),
                recommendationDistributionService
                        .findRecommendationDistribution(),
                macroSnapshotService.findLatest(),
                dashboardOverviewRepository
                        .findScenarioSummaries(normalizedRecommendation)
                        .stream()
                        .map(scenarioSummaryMapper::toResponse)
                        .toList(),
                customerRiskPredictionService.findCustomers(
                        0,
                        10,
                        recommendationFilter(normalizedRecommendation),
                        "probability",
                        "desc"
                ).getCustomers(),
                filterContext
        );
    }

    private DashboardFilterContextResponse createFilterContext(
            String recommendation,
            RiskOverviewSummaryResponse overview
    ) {
        int selectedCustomers = overview.getTotalCustomers();

        if (recommendation != null) {
            selectedCustomers = switch (recommendation) {
                case "Approve" -> overview.getApproveCount();
                case "Review" -> overview.getReviewCount();
                case "Reject" -> overview.getRejectCount();
                default -> throw new IllegalStateException(
                        "Unexpected normalized recommendation: "
                        + recommendation
                );
            };
        }

        return new DashboardFilterContextResponse(
                recommendation != null,
                recommendation,
                selectedCustomers,
                overview.getTotalCustomers()
        );
    }

    private String normalizeRecommendation(String recommendation) {
        if (recommendation == null || recommendation.isBlank()) {
            return null;
        }

        return switch (
                recommendation.trim().toLowerCase(Locale.ROOT)
        ) {
            case "approve" -> "Approve";
            case "review" -> "Review";
            case "reject" -> "Reject";
            default -> throw new InvalidCustomerFilterException(
                    "recommendation must be Approve, Review, or Reject"
            );
        };
    }

    private CustomerRiskFilter recommendationFilter(
            String recommendation
    ) {
        return new CustomerRiskFilter(
                null,
                recommendation,
                null,
                null,
                null,
                null,
                null,
                null
        );
    }
}
