package com.caliper.risk.reporting.repository;

import com.caliper.risk.reporting.dto.ReportSummaryResponse;
import com.caliper.risk.reporting.model.ReportFile;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.util.List;

@Repository
public class ReportRepository {
    private final JdbcTemplate jdbcTemplate;

    public ReportRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<ReportSummaryResponse> findAll() {
        return jdbcTemplate.query("""
                select report_id, report_name, report_type, schedule, date_from, date_to,
                       generated_at, generated_by, file_name
                from analytics.generated_report
                order by generated_at desc, report_id desc
                """, (resultSet, rowNumber) -> new ReportSummaryResponse(
                resultSet.getLong("report_id"), resultSet.getString("report_name"),
                resultSet.getString("report_type"), resultSet.getString("schedule"),
                resultSet.getObject("date_from", LocalDate.class), resultSet.getObject("date_to", LocalDate.class),
                resultSet.getTimestamp("generated_at").toLocalDateTime(), resultSet.getString("generated_by"),
                resultSet.getString("file_name")
        ));
    }

    public ReportSummaryResponse save(String name, String type, LocalDate from, LocalDate to, String generatedBy, String fileName, byte[] pdf) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement("""
                    insert into analytics.generated_report
                        (report_name, report_type, schedule, date_from, date_to, generated_by, file_name, pdf_content)
                    values (?, ?, 'on_demand', ?, ?, ?, ?, ?)
                    """, new String[] {"report_id"});
            statement.setString(1, name);
            statement.setString(2, type);
            statement.setDate(3, Date.valueOf(from));
            statement.setDate(4, Date.valueOf(to));
            statement.setString(5, generatedBy);
            statement.setString(6, fileName);
            statement.setBytes(7, pdf);
            return statement;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key == null) throw new IllegalStateException("Generated report did not return an identifier");
        return findSummary(key.longValue());
    }

    public ReportSummaryResponse findSummary(long reportId) {
        return findAll().stream().filter(report -> report.reportId() == reportId).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Report not found"));
    }

    public ReportFile findFile(long reportId) {
        List<ReportFile> files = jdbcTemplate.query(
                "select file_name, pdf_content from analytics.generated_report where report_id = ?",
                (resultSet, rowNumber) -> new ReportFile(resultSet.getString("file_name"), resultSet.getBytes("pdf_content")), reportId);
        if (files.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Report not found");
        return files.get(0);
    }
}
