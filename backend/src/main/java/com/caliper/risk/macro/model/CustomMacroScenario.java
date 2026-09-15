package com.caliper.risk.macro.model;

import java.time.LocalDateTime;

public record CustomMacroScenario(
        long scenarioId,
        String scenarioName,
        double unemploymentRate,
        double gdpGrowthYoy,
        double inflationYoy,
        double fedFundsRate,
        double yieldCurve10y2y,
        String macroRegime,
        double macroMultiplier,
        LocalDateTime lastModifiedAt
) {}
