package com.caliper.risk.customer.repository;

import com.caliper.risk.customer.model.CustomerDetail;
import com.caliper.risk.customer.model.CustomerScenario;
import com.caliper.risk.customer.dto.CustomerNavigationResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class CustomerDetailRepository {

    private final JdbcTemplate jdbcTemplate;

    public CustomerDetailRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public CustomerDetail findByCustomerId(int customerId) {
        String sql = """
                select
                    customer_id,
                    limit_bal,
                    sex,
                    education,
                    marriage,
                    age,
                    actual_default_next_month,
                    predicted_default,
                    base_default_probability,
                    risk_band,
                    decision_recommendation,
                    macro_snapshot_date,
                    macro_regime,
                    macro_score,
                    macro_multiplier,
                    macro_adjusted_default_probability,
                    macro_pd_change,
                    macro_adjusted_risk_band,
                    macro_adjusted_recommendation,
                    baseline_default_probability,
                    baseline_pd_change,
                    baseline_risk_band,
                    recovery_default_probability,
                    recovery_pd_change,
                    recovery_risk_band,
                    mild_stress_default_probability,
                    mild_stress_pd_change,
                    mild_stress_risk_band,
                    severe_stress_default_probability,
                    severe_stress_pd_change,
                    severe_stress_risk_band
                from analytics.fact_customer_risk_prediction
                where customer_id = ?
                """;

        List<CustomerDetail> details = jdbcTemplate.query(
                sql,
                this::toCustomerDetail,
                customerId
        );

        return details.isEmpty() ? null : details.get(0);
    }

    public CustomerNavigationResponse findNavigation(int customerId) {
        String sql = """
                select
                    (
                        select max(customer_id)
                        from analytics.fact_customer_risk_prediction
                        where customer_id < ?
                    ) as previous_customer_id,
                    (
                        select min(customer_id)
                        from analytics.fact_customer_risk_prediction
                        where customer_id > ?
                    ) as next_customer_id
                """;

        return jdbcTemplate.queryForObject(
                sql,
                (resultSet, rowNumber) -> new CustomerNavigationResponse(
                        (Integer) resultSet.getObject("previous_customer_id"),
                        (Integer) resultSet.getObject("next_customer_id")
                ),
                customerId,
                customerId
        );
    }

    private CustomerDetail toCustomerDetail(
            ResultSet resultSet,
            int rowNumber
    ) throws SQLException {
        return new CustomerDetail(
                resultSet.getInt("customer_id"),
                resultSet.getDouble("limit_bal"),
                resultSet.getInt("sex"),
                resultSet.getInt("education"),
                resultSet.getInt("marriage"),
                resultSet.getInt("age"),
                resultSet.getInt("actual_default_next_month"),
                resultSet.getInt("predicted_default"),
                resultSet.getDouble("base_default_probability"),
                resultSet.getString("risk_band"),
                resultSet.getString("decision_recommendation"),
                resultSet.getDate("macro_snapshot_date").toLocalDate(),
                resultSet.getString("macro_regime"),
                resultSet.getDouble("macro_score"),
                resultSet.getDouble("macro_multiplier"),
                resultSet.getDouble(
                        "macro_adjusted_default_probability"
                ),
                resultSet.getDouble("macro_pd_change"),
                resultSet.getString("macro_adjusted_risk_band"),
                resultSet.getString("macro_adjusted_recommendation"),
                scenarios(resultSet)
        );
    }

    private List<CustomerScenario> scenarios(
            ResultSet resultSet
    ) throws SQLException {
        return List.of(
                scenario(resultSet, "baseline", "baseline"),
                scenario(resultSet, "recovery", "recovery"),
                scenario(resultSet, "mild_stress", "mild_stress"),
                scenario(resultSet, "severe_stress", "severe_stress")
        );
    }

    private CustomerScenario scenario(
            ResultSet resultSet,
            String scenario,
            String columnPrefix
    ) throws SQLException {
        String riskBand = resultSet.getString(
                columnPrefix + "_risk_band"
        );

        return new CustomerScenario(
                scenario,
                resultSet.getDouble(
                        columnPrefix + "_default_probability"
                ),
                resultSet.getDouble(columnPrefix + "_pd_change"),
                riskBand,
                recommendationFor(riskBand)
        );
    }

    private String recommendationFor(String riskBand) {
        return switch (riskBand) {
            case "Low" -> "Approve";
            case "Medium", "High" -> "Review";
            case "Critical" -> "Reject";
            default -> throw new IllegalStateException(
                    "Unexpected risk band: " + riskBand
            );
        };
    }
}
