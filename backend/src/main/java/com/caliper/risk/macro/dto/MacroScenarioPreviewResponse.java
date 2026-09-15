package com.caliper.risk.macro.dto;

public record MacroScenarioPreviewResponse(
        double macroScore,
        double macroMultiplier,
        double avgDefaultProbability,
        int totalCustomers,
        int approveCount,
        int reviewCount,
        int rejectCount,
        double approveDeltaPp,
        double reviewDeltaPp,
        double rejectDeltaPp
) {}
