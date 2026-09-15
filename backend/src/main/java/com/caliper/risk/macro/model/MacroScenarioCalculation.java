package com.caliper.risk.macro.model;

public record MacroScenarioCalculation(
        double avgDefaultProbability,
        double minDefaultProbability,
        double maxDefaultProbability,
        int lowCount,
        int mediumCount,
        int highCount,
        int criticalCount,
        int approveCount,
        int reviewCount,
        int rejectCount,
        int totalCustomers,
        double approveDeltaPp,
        double reviewDeltaPp,
        double rejectDeltaPp
) {}
