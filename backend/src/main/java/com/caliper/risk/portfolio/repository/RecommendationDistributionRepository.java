package com.caliper.risk.portfolio.repository;

import com.caliper.risk.portfolio.model.RecommendationDistribution;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class RecommendationDistributionRepository {
    
    private final JdbcTemplate jdbcTemplate;

    public RecommendationDistributionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<RecommendationDistribution> findRecommendationDistribution() {
        String sql = """
                select
                    macro_adjusted_recommendation as recommendation,
                    count(*) as customer_count
                from analytics.fact_customer_risk_prediction
                group by macro_adjusted_recommendation
                order by
                    case macro_adjusted_recommendation
                        when 'Approve' then 1
                        when 'Review' then 2
                        when 'Reject' then 3
                        else 4
                    end
                """;

        return jdbcTemplate.query(
                sql,
                (resultSet, rowNumber) -> new RecommendationDistribution(
                        resultSet.getString("recommendation"),
                        resultSet.getInt("customer_count")
                )
        );
    }
}
