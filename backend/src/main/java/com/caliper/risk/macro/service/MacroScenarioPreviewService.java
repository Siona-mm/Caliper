package com.caliper.risk.macro.service;

import com.caliper.risk.macro.dto.MacroScenarioPreviewRequest;
import com.caliper.risk.macro.dto.MacroScenarioPreviewResponse;
import com.caliper.risk.macro.dto.MacroScenarioEditorRequest;
import com.caliper.risk.macro.model.MacroScenarioCalculation;
import com.caliper.risk.macro.repository.MacroScenarioPreviewRepository;
import org.springframework.stereotype.Service;

@Service
public class MacroScenarioPreviewService {
    private final MacroScenarioPreviewRepository repository;

    public MacroScenarioPreviewService(MacroScenarioPreviewRepository repository) {
        this.repository = repository;
    }

    public MacroScenarioPreviewResponse preview(MacroScenarioPreviewRequest request) {
        double score = score(request);
        double multiplier = multiplier(score);
        MacroScenarioCalculation calculation = repository.calculate(multiplier);
        return new MacroScenarioPreviewResponse(score, multiplier, calculation.avgDefaultProbability(),
                calculation.totalCustomers(), calculation.approveCount(), calculation.reviewCount(), calculation.rejectCount(),
                calculation.approveDeltaPp(), calculation.reviewDeltaPp(), calculation.rejectDeltaPp());
    }

    public double multiplier(MacroScenarioEditorRequest request) {
        return multiplier(score(new MacroScenarioPreviewRequest(request.unemploymentRate(), request.gdpGrowthYoy(),
                request.inflationYoy(), request.fedFundsRate(), request.yieldCurve10y2y())));
    }

    private double score(MacroScenarioPreviewRequest request) {
        double score = 0;
        score += request.unemploymentRate() >= 7 ? 1.2 : request.unemploymentRate() >= 5.5 ? 0.8 : request.unemploymentRate() >= 4.5 ? 0.4 : 0;
        score += request.gdpGrowthYoy() <= 0 ? 1.2 : request.gdpGrowthYoy() <= 1 ? 0.8 : request.gdpGrowthYoy() <= 2 ? 0.3 : 0;
        score += request.inflationYoy() >= 6 ? 1.0 : request.inflationYoy() >= 4 ? 0.6 : request.inflationYoy() >= 3 ? 0.3 : 0;
        score += request.fedFundsRate() >= 6 ? 0.8 : request.fedFundsRate() >= 4.5 ? 0.4 : 0;
        score += request.yieldCurve10y2y() <= 0 ? 0.7 : request.yieldCurve10y2y() <= 0.5 ? 0.3 : 0;
        return Math.round(score * 100.0) / 100.0;
    }

    private double multiplier(double score) {
        if (score <= 1) return 0.95;
        if (score <= 2) return 1.00;
        if (score <= 3) return 1.15;
        if (score <= 4) return 1.35;
        return 1.60;
    }
}
