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
                with snapshot_dates as (
                    select
                        max(macro_snapshot_date) as current_snapshot_date
                    from analytics.fact_customer_risk_prediction
                ), snapshot_pair as (
                    select
                        current_snapshot_date,
                        (
                            select max(macro_snapshot_date)
                            from analytics.fact_customer_risk_prediction
                            where macro_snapshot_date < current_snapshot_date
                        ) as prior_snapshot_date
                    from snapshot_dates
                ), recommendation_values(recommendation, display_order) as (
                    values ('Approve', 1), ('Review', 2), ('Reject', 3)
                ), current_counts as (
                    select
                        macro_adjusted_recommendation as recommendation,
                        count(*) as customer_count
                    from analytics.fact_customer_risk_prediction
                    cross join snapshot_pair
                    where macro_snapshot_date = current_snapshot_date
                    group by macro_adjusted_recommendation
                ), prior_counts as (
                    select
                        macro_adjusted_recommendation as recommendation,
                        count(*) as customer_count
                    from analytics.fact_customer_risk_prediction
                    cross join snapshot_pair
                    where macro_snapshot_date = prior_snapshot_date
                    group by macro_adjusted_recommendation
                ), snapshot_totals as (
                    select
                        sum(current_counts.customer_count) as current_total,
                        sum(prior_counts.customer_count) as prior_total
                    from recommendation_values
                    left join current_counts using (recommendation)
                    left join prior_counts using (recommendation)
                )
                select
                    recommendation_values.recommendation,
                    coalesce(current_counts.customer_count, 0) as customer_count,
                    case
                        when snapshot_pair.prior_snapshot_date is null
                            or snapshot_totals.prior_total is null
                            or snapshot_totals.prior_total = 0
                            or snapshot_totals.current_total is null
                            or snapshot_totals.current_total = 0
                        then null
                        else round(
                            (
                                coalesce(current_counts.customer_count, 0)::numeric
                                / snapshot_totals.current_total * 100
                            ) - (
                                coalesce(prior_counts.customer_count, 0)::numeric
                                / snapshot_totals.prior_total * 100
                            ),
                            4
                        )
                    end as percentage_point_delta
                from recommendation_values
                cross join snapshot_pair
                cross join snapshot_totals
                left join current_counts using (recommendation)
                left join prior_counts using (recommendation)
                order by recommendation_values.display_order
                """;

        return jdbcTemplate.query(
                sql,
                (resultSet, rowNumber) -> new RecommendationDistribution(
                        resultSet.getString("recommendation"),
                        resultSet.getInt("customer_count"),
                        resultSet.getBigDecimal("percentage_point_delta")
                )
        );
    }
}
