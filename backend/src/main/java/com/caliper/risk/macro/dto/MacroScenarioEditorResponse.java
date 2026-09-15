package com.caliper.risk.macro.dto;

public record MacroScenarioEditorResponse(
        long scenarioId,
        String scenarioName,
        String scenarioType,
        double unemploymentRate,
        double gdpGrowthYoy,
        double inflationYoy,
        double fedFundsRate,
        double yieldCurve10y2y,
        String macroRegime,
        String lastModifiedAt
) {}
