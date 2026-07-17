package com.caliper.risk.repository;

import com.caliper.risk.model.CustomerRiskPrediction;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class CustomerRiskPredictionRepository {

    private final JdbcTemplate jdbcTemplate;

    public CustomerRiskPredictionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<CustomerRiskPrediction> findTopRiskCustomers(int limit) {
        String sql = """
                select
                    customer_id,
                    limit_bal,
                    age,
                    actual_default_next_month,
                    base_default_probability,
                    risk_band,
                    decision_recommendation,
                    macro_regime,
                    macro_score,
                    macro_multiplier,
                    macro_adjusted_default_probability,
                    macro_pd_change,
                    macro_adjusted_risk_band,
                    macro_adjusted_recommendation,
                    baseline_default_probability,
                    recovery_default_probability,
                    mild_stress_default_probability,
                    severe_stress_default_probability
                from analytics.fact_customer_risk_prediction
                order by macro_adjusted_default_probability desc
                limit ?
                """;

        return jdbcTemplate.query(
                sql,
                (resultSet, rowNumber) -> new CustomerRiskPrediction(
                        resultSet.getInt("customer_id"),
                        resultSet.getDouble("limit_bal"),
                        resultSet.getInt("age"),
                        resultSet.getInt("actual_default_next_month"),
                        resultSet.getDouble("base_default_probability"),
                        resultSet.getString("risk_band"),
                        resultSet.getString("decision_recommendation"),
                        resultSet.getString("macro_regime"),
                        resultSet.getDouble("macro_score"),
                        resultSet.getDouble("macro_multiplier"),
                        resultSet.getDouble("macro_adjusted_default_probability"),
                        resultSet.getDouble("macro_pd_change"),
                        resultSet.getString("macro_adjusted_risk_band"),
                        resultSet.getString("macro_adjusted_recommendation"),
                        resultSet.getDouble("baseline_default_probability"),
                        resultSet.getDouble("recovery_default_probability"),
                        resultSet.getDouble("mild_stress_default_probability"),
                        resultSet.getDouble("severe_stress_default_probability")
                ),
                limit
        );
    }

    public List<CustomerRiskPrediction> findByRiskBand(String riskBand, int limit) {
        String sql = """
                select
                    customer_id,
                    limit_bal,
                    age,
                    actual_default_next_month,
                    base_default_probability,
                    risk_band,
                    decision_recommendation,
                    macro_regime,
                    macro_score,
                    macro_multiplier,
                    macro_adjusted_default_probability,
                    macro_pd_change,
                    macro_adjusted_risk_band,
                    macro_adjusted_recommendation,
                    baseline_default_probability,
                    recovery_default_probability,
                    mild_stress_default_probability,
                    severe_stress_default_probability
                from analytics.fact_customer_risk_prediction
                where risk_band = ?
                order by macro_adjusted_default_probability desc
                limit ?
                """;

        return jdbcTemplate.query(
                sql,
                (resultSet, rowNumber) -> new CustomerRiskPrediction(
                        resultSet.getInt("customer_id"),
                        resultSet.getDouble("limit_bal"),
                        resultSet.getInt("age"),
                        resultSet.getInt("actual_default_next_month"),
                        resultSet.getDouble("base_default_probability"),
                        resultSet.getString("risk_band"),
                        resultSet.getString("decision_recommendation"),
                        resultSet.getString("macro_regime"),
                        resultSet.getDouble("macro_score"),
                        resultSet.getDouble("macro_multiplier"),
                        resultSet.getDouble("macro_adjusted_default_probability"),
                        resultSet.getDouble("macro_pd_change"),
                        resultSet.getString("macro_adjusted_risk_band"),
                        resultSet.getString("macro_adjusted_recommendation"),
                        resultSet.getDouble("baseline_default_probability"),
                        resultSet.getDouble("recovery_default_probability"),
                        resultSet.getDouble("mild_stress_default_probability"),
                        resultSet.getDouble("severe_stress_default_probability")
                ),
                riskBand,
                limit
        );
    }

    public CustomerRiskPrediction findByCustomerId(int customerId) {
        String sql = """
                select
                    customer_id,
                    limit_bal,
                    age,
                    actual_default_next_month,
                    base_default_probability,
                    risk_band,
                    decision_recommendation,
                    macro_regime,
                    macro_score,
                    macro_multiplier,
                    macro_adjusted_default_probability,
                    macro_pd_change,
                    macro_adjusted_risk_band,
                    macro_adjusted_recommendation,
                    baseline_default_probability,
                    recovery_default_probability,
                    mild_stress_default_probability,
                    severe_stress_default_probability
                from analytics.fact_customer_risk_prediction
                where customer_id = ?
                """;

        List<CustomerRiskPrediction> predictions = jdbcTemplate.query(
                sql,
                (resultSet, rowNumber) -> new CustomerRiskPrediction(
                        resultSet.getInt("customer_id"),
                        resultSet.getDouble("limit_bal"),
                        resultSet.getInt("age"),
                        resultSet.getInt("actual_default_next_month"),
                        resultSet.getDouble("base_default_probability"),
                        resultSet.getString("risk_band"),
                        resultSet.getString("decision_recommendation"),
                        resultSet.getString("macro_regime"),
                        resultSet.getDouble("macro_score"),
                        resultSet.getDouble("macro_multiplier"),
                        resultSet.getDouble("macro_adjusted_default_probability"),
                        resultSet.getDouble("macro_pd_change"),
                        resultSet.getString("macro_adjusted_risk_band"),
                        resultSet.getString("macro_adjusted_recommendation"),
                        resultSet.getDouble("baseline_default_probability"),
                        resultSet.getDouble("recovery_default_probability"),
                        resultSet.getDouble("mild_stress_default_probability"),
                        resultSet.getDouble("severe_stress_default_probability")
                ),
                customerId
        );

        return predictions.isEmpty() ? null : predictions.get(0);
    }
}
