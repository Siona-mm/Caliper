package com.caliper.risk.customer.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class CustomerHistoryResponse {

    private final Long pipelineRunId;
    private final LocalDateTime completedAt;
    private final LocalDate macroSnapshotDate;
    private final double macroAdjustedDefaultProbability;
    private final double macroPdChange;
    private final String macroAdjustedRiskBand;
    private final String macroAdjustedRecommendation;

    public CustomerHistoryResponse(
            Long pipelineRunId,
            LocalDateTime completedAt,
            LocalDate macroSnapshotDate,
            double macroAdjustedDefaultProbability,
            double macroPdChange,
            String macroAdjustedRiskBand,
            String macroAdjustedRecommendation
    ) {
        this.pipelineRunId = pipelineRunId;
        this.completedAt = completedAt;
        this.macroSnapshotDate = macroSnapshotDate;
        this.macroAdjustedDefaultProbability =
                macroAdjustedDefaultProbability;
        this.macroPdChange = macroPdChange;
        this.macroAdjustedRiskBand = macroAdjustedRiskBand;
        this.macroAdjustedRecommendation = macroAdjustedRecommendation;
    }

    public Long getPipelineRunId() {
        return pipelineRunId;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public LocalDate getMacroSnapshotDate() {
        return macroSnapshotDate;
    }

    public double getMacroAdjustedDefaultProbability() {
        return macroAdjustedDefaultProbability;
    }

    public double getMacroPdChange() {
        return macroPdChange;
    }

    public String getMacroAdjustedRiskBand() {
        return macroAdjustedRiskBand;
    }

    public String getMacroAdjustedRecommendation() {
        return macroAdjustedRecommendation;
    }
}