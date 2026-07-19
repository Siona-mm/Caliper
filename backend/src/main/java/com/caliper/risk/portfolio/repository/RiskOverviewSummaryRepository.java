package com.caliper.risk.portfolio.repository;

import com.caliper.risk.portfolio.model.RiskOverviewSummary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class RiskOverviewSummaryRepository {

    private final JdbcTemplate jdbcTemplate;

    public RiskOverviewSummaryRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public RiskOverviewSummary findOverviewSummary() {
        String sql = """
                select
                    count(*) as total_customers,
                    avg(macro_adjusted_default_probability) as avg_macro_adjusted_default_probability,
                    count(*) filter (where macro_adjusted_risk_band = 'Critical') as critical_customers,
                    count(*) filter (where macro_adjusted_recommendation = 'Approve') as approve_count,
                    count(*) filter (where macro_adjusted_recommendation = 'Review') as review_count,
                    count(*) filter (where macro_adjusted_recommendation = 'Reject') as reject_count
                from analytics.fact_customer_risk_prediction
                """;

        return jdbcTemplate.queryForObject(
                sql,
                (resultSet, rowNumber) -> new RiskOverviewSummary(
                        resultSet.getInt("total_customers"),
                        resultSet.getDouble("avg_macro_adjusted_default_probability"),
                        resultSet.getInt("critical_customers"),
                        resultSet.getInt("approve_count"),
                        resultSet.getInt("review_count"),
                        resultSet.getInt("reject_count")
                )
        );
    }
}