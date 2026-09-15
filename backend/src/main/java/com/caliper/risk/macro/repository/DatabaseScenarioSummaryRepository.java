package com.caliper.risk.macro.repository;

import com.caliper.risk.macro.model.ScenarioSummary;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Primary
public class DatabaseScenarioSummaryRepository implements ScenarioSummaryRepository {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseScenarioSummaryRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<ScenarioSummary> findAll() {
        String sql = """
                with latest_macro as (
                    select macro_multiplier
                    from analytics.fact_macro_snapshot
                    order by macro_snapshot_id desc
                    limit 1
                ),
                scenario_rows as (
                    select
                        scenario.scenario,
                        scenario.scenario_name,
                        scenario.sort_order,
                        scenario.macro_multiplier,
                        scenario.default_probability,
                        scenario.risk_band
                    from analytics.fact_customer_risk_prediction prediction
                    cross join latest_macro
                    cross join lateral (
                        values
                            ('current_macro', 'Current Macro', 1, latest_macro.macro_multiplier, prediction.macro_adjusted_default_probability, prediction.macro_adjusted_risk_band),
                            ('baseline', 'Baseline', 2, 1.00, prediction.baseline_default_probability, prediction.baseline_risk_band),
                            ('recovery', 'Recovery', 3, 0.90, prediction.recovery_default_probability, prediction.recovery_risk_band),
                            ('mild_stress', 'Mild Stress', 4, 1.20, prediction.mild_stress_default_probability, prediction.mild_stress_risk_band),
                            ('severe_stress', 'Severe Stress', 5, 1.50, prediction.severe_stress_default_probability, prediction.severe_stress_risk_band)
                    ) as scenario(scenario, scenario_name, sort_order, macro_multiplier, default_probability, risk_band)
                )
                select
                    scenario,
                    scenario_name,
                    'system_default' as scenario_type,
                    macro_multiplier,
                    avg(default_probability) as avg_default_probability,
                    min(default_probability) as min_default_probability,
                    max(default_probability) as max_default_probability,
                    count(*) filter (where risk_band = 'Low') as low_count,
                    count(*) filter (where risk_band = 'Medium') as medium_count,
                    count(*) filter (where risk_band = 'High') as high_count,
                    count(*) filter (where risk_band = 'Critical') as critical_count,
                    count(*) filter (where risk_band = 'Low') as approve_count,
                    count(*) filter (where risk_band in ('Medium', 'High')) as review_count,
                    count(*) filter (where risk_band = 'Critical') as reject_count
                from scenario_rows
                group by scenario, scenario_name, sort_order, macro_multiplier
                order by sort_order
                """;

        return jdbcTemplate.query(
                sql,
                (resultSet, rowNumber) -> new ScenarioSummary(
                        resultSet.getString("scenario"),
                        resultSet.getString("scenario_name"),
                        resultSet.getString("scenario_type"),
                        resultSet.getDouble("macro_multiplier"),
                        null,
                        resultSet.getDouble("avg_default_probability"),
                        resultSet.getDouble("min_default_probability"),
                        resultSet.getDouble("max_default_probability"),
                        resultSet.getInt("low_count"),
                        resultSet.getInt("medium_count"),
                        resultSet.getInt("high_count"),
                        resultSet.getInt("critical_count"),
                        resultSet.getInt("approve_count"),
                        resultSet.getInt("review_count"),
                        resultSet.getInt("reject_count")
                )
        );
    }
}
