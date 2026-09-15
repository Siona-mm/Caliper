package com.caliper.risk.monitoring.repository;

import com.caliper.risk.monitoring.dto.AlertSummaryResponse;
import com.caliper.risk.monitoring.dto.MonitoringAlertResponse;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Repository
public class MonitoringAlertRepository {

    private final JdbcTemplate jdbcTemplate;

    public MonitoringAlertRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public void refreshGeneratedAlerts() {
        jdbcTemplate.update("""
                insert into analytics.monitoring_alert (
                    alert_key, severity, title, description, source_type, source_id
                )
                select
                    'macro-snapshot-stale:' || latest.snapshot_date,
                    'critical',
                    'Macro snapshot is stale',
                    'The latest macro snapshot is dated ' || to_char(latest.snapshot_date, 'Mon DD, YYYY') ||
                        '. Portfolio risk may not reflect current economic conditions.',
                    'macro_snapshot',
                    latest.snapshot_date::text
                from (select max(snapshot_date) as snapshot_date from analytics.fact_macro_snapshot) latest
                where latest.snapshot_date is not null
                  and latest.snapshot_date < current_date - 1
                on conflict (alert_key) do nothing
                """);

        jdbcTemplate.update("""
                update analytics.monitoring_alert alert
                set status = 'resolved', resolved_at = current_timestamp
                where alert.source_type = 'macro_snapshot'
                  and alert.status = 'open'
                  and not exists (
                    select 1 from analytics.fact_macro_snapshot snapshot
                    where snapshot.snapshot_date = alert.source_id::date
                      and snapshot.snapshot_date < current_date - 1
                  )
                """);

        jdbcTemplate.update("""
                insert into analytics.monitoring_alert (
                    alert_key, severity, title, description, source_type, source_id
                )
                select
                    'pipeline-running:' || run.pipeline_run_id,
                    'warning',
                    'Pipeline run has not completed',
                    'Pipeline run ' || run.pipeline_run_id || ' has remained in progress for more than two hours.',
                    'pipeline_run',
                    run.pipeline_run_id::text
                from analytics.fact_pipeline_run run
                where run.status = 'running'
                  and run.started_at < current_timestamp - interval '2 hours'
                on conflict (alert_key) do nothing
                """);

        jdbcTemplate.update("""
                update analytics.monitoring_alert alert
                set status = 'resolved', resolved_at = current_timestamp
                where alert.source_type = 'pipeline_run'
                  and alert.status = 'open'
                  and not exists (
                    select 1 from analytics.fact_pipeline_run run
                    where run.pipeline_run_id::text = alert.source_id
                      and run.status = 'running'
                      and run.started_at < current_timestamp - interval '2 hours'
                  )
                """);
    }

    public AlertSummaryResponse summarizeOpen() {
        return jdbcTemplate.queryForObject("""
                select
                    count(*) filter (where severity = 'critical')::int as critical,
                    count(*) filter (where severity = 'warning')::int as warning,
                    count(*) filter (where severity = 'info')::int as info
                from analytics.monitoring_alert
                where status = 'open'
                """, (resultSet, rowNumber) -> new AlertSummaryResponse(
                resultSet.getInt("critical"),
                resultSet.getInt("warning"),
                resultSet.getInt("info")
        ));
    }

    public List<MonitoringAlertResponse> findAll(String severity) {
        String normalized = severity == null || severity.isBlank() ? null : severity.toLowerCase(Locale.ROOT);
        if (normalized != null && !List.of("critical", "warning", "info").contains(normalized)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown alert severity");
        }
        String sql = """
                select alert_id, severity, title, description, status, source_type, source_id,
                       detected_at, acknowledged_at, acknowledged_by
                from analytics.monitoring_alert
                where status in ('open', 'acknowledged')
                  and (?::varchar is null or severity = ?)
                order by case severity when 'critical' then 1 when 'warning' then 2 else 3 end,
                         detected_at desc
                """;
        return jdbcTemplate.query(sql, this::mapAlert, normalized, normalized);
    }

    public MonitoringAlertResponse acknowledge(long alertId, String email) {
        int updated = jdbcTemplate.update("""
                update analytics.monitoring_alert
                set status = 'acknowledged', acknowledged_at = current_timestamp, acknowledged_by = ?
                where alert_id = ? and status = 'open'
                """, email, alertId);
        if (updated == 0) {
            Integer exists = jdbcTemplate.queryForObject(
                    "select count(*) from analytics.monitoring_alert where alert_id = ?",
                    Integer.class,
                    alertId
            );
            if (exists == null || exists == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Alert not found");
        }
        return jdbcTemplate.queryForObject("""
                select alert_id, severity, title, description, status, source_type, source_id,
                       detected_at, acknowledged_at, acknowledged_by
                from analytics.monitoring_alert where alert_id = ?
                """, this::mapAlert, alertId);
    }

    private MonitoringAlertResponse mapAlert(java.sql.ResultSet resultSet, int rowNumber) throws java.sql.SQLException {
        return new MonitoringAlertResponse(
                resultSet.getLong("alert_id"),
                resultSet.getString("severity"),
                resultSet.getString("title"),
                resultSet.getString("description"),
                resultSet.getString("status"),
                resultSet.getString("source_type"),
                resultSet.getString("source_id"),
                resultSet.getObject("detected_at", LocalDateTime.class),
                resultSet.getObject("acknowledged_at", LocalDateTime.class),
                resultSet.getString("acknowledged_by")
        );
    }
}
