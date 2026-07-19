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
                select
                    scenario,
                    avg_default_probability,
                    min_default_probability,
                    max_default_probability,
                    low_count,
                    medium_count,
                    high_count,
                    critical_count,
                    approve_count,
                    review_count,
                    reject_count
                from analytics.fact_macro_scenario_summary
                order by scenario_summary_id
                """;

        return jdbcTemplate.query(
                sql,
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