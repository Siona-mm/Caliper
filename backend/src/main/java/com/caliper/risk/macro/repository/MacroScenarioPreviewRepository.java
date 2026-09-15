package com.caliper.risk.macro.repository;

import com.caliper.risk.macro.model.MacroScenarioCalculation;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class MacroScenarioPreviewRepository {
    private final JdbcTemplate jdbcTemplate;

    public MacroScenarioPreviewRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public MacroScenarioCalculation calculate(double multiplier) {
        return jdbcTemplate.queryForObject("""
                with prediction as (
                    select least(base_default_probability * ?, 0.95) as adjusted_pd,
                           macro_adjusted_recommendation as current_recommendation
                    from analytics.fact_customer_risk_prediction
                ), summary as (
                    select avg(adjusted_pd) as avg_pd, min(adjusted_pd) as min_pd, max(adjusted_pd) as max_pd,
                           count(*) filter (where adjusted_pd < 0.10) as low_count,
                           count(*) filter (where adjusted_pd >= 0.10 and adjusted_pd < 0.25) as medium_count,
                           count(*) filter (where adjusted_pd >= 0.25 and adjusted_pd < 0.45) as high_count,
                           count(*) filter (where adjusted_pd >= 0.45) as critical_count,
                           count(*) filter (where adjusted_pd < 0.10) as approve_count,
                           count(*) filter (where adjusted_pd >= 0.10 and adjusted_pd < 0.45) as review_count,
                           count(*) filter (where adjusted_pd >= 0.45) as reject_count,
                           count(*) filter (where current_recommendation = 'Approve') as current_approve_count,
                           count(*) filter (where current_recommendation = 'Review') as current_review_count,
                           count(*) filter (where current_recommendation = 'Reject') as current_reject_count,
                           count(*) as total_count
                    from prediction
                )
                select *,
                       (approve_count - current_approve_count) * 100.0 / nullif(total_count, 0) as approve_delta,
                       (review_count - current_review_count) * 100.0 / nullif(total_count, 0) as review_delta,
                       (reject_count - current_reject_count) * 100.0 / nullif(total_count, 0) as reject_delta
                from summary
                """, (resultSet, rowNumber) -> new MacroScenarioCalculation(
                resultSet.getDouble("avg_pd"), resultSet.getDouble("min_pd"), resultSet.getDouble("max_pd"),
                resultSet.getInt("low_count"), resultSet.getInt("medium_count"), resultSet.getInt("high_count"),
                resultSet.getInt("critical_count"), resultSet.getInt("approve_count"), resultSet.getInt("review_count"),
                resultSet.getInt("reject_count"), resultSet.getInt("total_count"), resultSet.getDouble("approve_delta"),
                resultSet.getDouble("review_delta"), resultSet.getDouble("reject_delta")
        ), multiplier);
    }
}
