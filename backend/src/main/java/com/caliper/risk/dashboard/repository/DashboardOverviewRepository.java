package com.caliper.risk.dashboard.repository;

import com.caliper.risk.macro.model.ScenarioSummary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Types;
import java.util.List;

@Repository
public class DashboardOverviewRepository {

    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    public DashboardOverviewRepository(JdbcTemplate jdbcTemplate) {
        this.namedParameterJdbcTemplate =
                new NamedParameterJdbcTemplate(jdbcTemplate);
    }

    public List<ScenarioSummary> findScenarioSummaries(
            String recommendation
    ) {
        String sql = """
                with cohort as (
                    select
                        macro_adjusted_default_probability,
                        macro_adjusted_risk_band,
                        baseline_default_probability,
                        baseline_risk_band,
                        recovery_default_probability,
                        recovery_risk_band,
                        mild_stress_default_probability,
                        mild_stress_risk_band,
                        severe_stress_default_probability,
                        severe_stress_risk_band
                    from analytics.fact_customer_risk_prediction
                    where (
                        :recommendation is null
                        or macro_adjusted_recommendation = :recommendation
                    )
                ),
                scenario_rows as (
                    select
                        scenario.scenario,
                        scenario.sort_order,
                        scenario.default_probability,
                        scenario.risk_band
                    from cohort
                    cross join lateral (
                        values
                            (
                                'current_macro',
                                1,
                                macro_adjusted_default_probability,
                                macro_adjusted_risk_band
                            ),
                            (
                                'baseline',
                                2,
                                baseline_default_probability,
                                baseline_risk_band
                            ),
                            (
                                'recovery',
                                3,
                                recovery_default_probability,
                                recovery_risk_band
                            ),
                            (
                                'mild_stress',
                                4,
                                mild_stress_default_probability,
                                mild_stress_risk_band
                            ),
                            (
                                'severe_stress',
                                5,
                                severe_stress_default_probability,
                                severe_stress_risk_band
                            )
                    ) as scenario(
                        scenario,
                        sort_order,
                        default_probability,
                        risk_band
                    )
                )
                select
                    scenario,
                    avg(default_probability) as avg_default_probability,
                    min(default_probability) as min_default_probability,
                    max(default_probability) as max_default_probability,
                    count(*) filter (
                        where risk_band = 'Low'
                    ) as low_count,
                    count(*) filter (
                        where risk_band = 'Medium'
                    ) as medium_count,
                    count(*) filter (
                        where risk_band = 'High'
                    ) as high_count,
                    count(*) filter (
                        where risk_band = 'Critical'
                    ) as critical_count,
                    count(*) filter (
                        where risk_band = 'Low'
                    ) as approve_count,
                    count(*) filter (
                        where risk_band in ('Medium', 'High')
                    ) as review_count,
                    count(*) filter (
                        where risk_band = 'Critical'
                    ) as reject_count
                from scenario_rows
                group by scenario, sort_order
                order by sort_order
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource()
                .addValue("recommendation", recommendation, Types.VARCHAR);

        return namedParameterJdbcTemplate.query(
                sql,
                parameters,
                (resultSet, rowNumber) -> new ScenarioSummary(
                        resultSet.getString("scenario"),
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
