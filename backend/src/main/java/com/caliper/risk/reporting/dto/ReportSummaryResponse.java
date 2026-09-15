package com.caliper.risk.reporting.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ReportSummaryResponse(
        long reportId,
        String reportName,
        String reportType,
        String schedule,
        LocalDate dateFrom,
        LocalDate dateTo,
        LocalDateTime lastGeneratedAt,
        String generatedBy,
        String fileName
) {}
