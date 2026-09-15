package com.caliper.risk.reporting.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CreateReportRequest(
        @NotBlank String reportType,
        @NotNull LocalDate dateFrom,
        @NotNull LocalDate dateTo
) {}
