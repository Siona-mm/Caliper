package com.caliper.risk.macro.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MacroScenarioEditorRequest(
        @NotBlank @Size(max = 120) String scenarioName,
        @NotNull Double unemploymentRate,
        @NotNull Double gdpGrowthYoy,
        @NotNull Double inflationYoy,
        @NotNull Double fedFundsRate,
        @NotNull Double yieldCurve10y2y,
        @NotBlank String macroRegime
) {}
