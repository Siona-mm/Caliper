package com.caliper.risk.portfolio.repository;

import com.caliper.risk.portfolio.model.RiskDistribution;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class RiskDistributionRepository {

    private final JdbcTemplate jdbcTemplate;

    public RiskDistributionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<RiskDistribution> findDistribution() {
        String sql = """
                select
                    macro_adjusted_risk_band as risk_band,
                    count(*) as customer_count
                from analytics.fact_customer_risk_prediction
                group by macro_adjusted_risk_band
                order by
                    case macro_adjusted_risk_band
                        when 'Low' then 1
                        when 'Medium' then 2
                        when 'High' then 3
                        when 'Critical' then 4
                        else 5
                    end
                """;

        return jdbcTemplate.query(
                sql,
                (resultSet, rowNumber) -> new RiskDistribution(
                        resultSet.getString("risk_band"),
                        resultSet.getInt("customer_count")
                )
        );
    }
}
