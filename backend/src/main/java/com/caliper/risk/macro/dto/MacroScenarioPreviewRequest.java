package com.caliper.risk.macro.dto;

import jakarta.validation.constraints.NotNull;

public record MacroScenarioPreviewRequest(
        @NotNull Double unemploymentRate,
        @NotNull Double gdpGrowthYoy,
        @NotNull Double inflationYoy,
        @NotNull Double fedFundsRate,
        @NotNull Double yieldCurve10y2y
) {}
