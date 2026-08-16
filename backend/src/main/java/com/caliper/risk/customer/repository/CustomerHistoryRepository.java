package com.caliper.risk.customer.repository;

import com.caliper.risk.customer.dto.CustomerHistoryResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public class CustomerHistoryRepository {

    private final JdbcTemplate jdbcTemplate;

    public CustomerHistoryRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<CustomerHistoryResponse> findHistoryByCustomerId(
            int customerId
    ) {
        String sql = """
                select
                    fpr.pipeline_run_id,
                    fpr.completed_at,
                    fch.macro_snapshot_date,
                    fch.macro_adjusted_default_probability,
                    fch.macro_pd_change,
                    fch.macro_adjusted_risk_band,
                    fch.macro_adjusted_recommendation
                from analytics.fact_customer_risk_prediction_history fch
                join analytics.fact_pipeline_run fpr
                    on fpr.pipeline_run_id = fch.pipeline_run_id
                where fch.customer_id = ?
                order by fpr.completed_at
                """;

        return jdbcTemplate.query(
                sql,
                (resultSet, rowNumber) -> new CustomerHistoryResponse(
                        resultSet.getLong("pipeline_run_id"),
                        resultSet.getObject(
                                "completed_at",
                                LocalDateTime.class
                        ),
                        resultSet.getObject(
                                "macro_snapshot_date",
                                LocalDate.class
                        ),
                        resultSet.getDouble(
                                "macro_adjusted_default_probability"
                        ),
                        resultSet.getDouble("macro_pd_change"),
                        resultSet.getString(
                                "macro_adjusted_risk_band"
                        ),
                        resultSet.getString(
                                "macro_adjusted_recommendation"
                        )
                ),
                customerId
        );
    }
}