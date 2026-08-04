package com.caliper.risk.customer.repository;

import com.caliper.risk.customer.model.CustomerRiskFilter;
import com.caliper.risk.customer.model.CustomerRiskPrediction;
import com.caliper.risk.customer.model.CustomerRiskSortDirection;
import com.caliper.risk.customer.model.CustomerRiskSortField;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.List;

@Repository
public class CustomerRiskPredictionRepository {

    private final JdbcTemplate jdbcTemplate;
    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    public CustomerRiskPredictionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.namedParameterJdbcTemplate =
                new NamedParameterJdbcTemplate(jdbcTemplate);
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
                this::toCustomerRiskPrediction,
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
                where macro_adjusted_risk_band = ?
                order by macro_adjusted_default_probability desc
                limit ?
                """;

        return jdbcTemplate.query(
                sql,
                this::toCustomerRiskPrediction,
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
                this::toCustomerRiskPrediction,
                customerId
        );

        return predictions.isEmpty() ? null : predictions.get(0);
    }

    private CustomerRiskPrediction toCustomerRiskPrediction(ResultSet resultSet, int rowNumber) throws SQLException {
        return new CustomerRiskPrediction(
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
        );
    }

    public List<CustomerRiskPrediction> findPage(
            CustomerRiskFilter filter,
            int size,
            long offset,
            CustomerRiskSortField sortField,
            CustomerRiskSortDirection sortDirection
    ) {
        String tieBreaker = sortField == CustomerRiskSortField.CUSTOMER_ID
                ? ""
                : ", customer_id asc";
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
                where (
                    :riskBand is null
                    or macro_adjusted_risk_band = :riskBand
                )
                and (
                    :recommendation is null
                    or macro_adjusted_recommendation = :recommendation
                )
                and (
                    :minProbability is null
                    or macro_adjusted_default_probability >= :minProbability
                )
                and (
                    :maxProbability is null
                    or macro_adjusted_default_probability <= :maxProbability
                )
                and (:minAge is null or age >= :minAge)
                and (:maxAge is null or age <= :maxAge)
                and (
                    :minLimitBalance is null
                    or limit_bal >= :minLimitBalance
                )
                and (
                    :maxLimitBalance is null
                    or limit_bal <= :maxLimitBalance
                )
                order by %s %s%s
                limit :size
                offset :offset
                """.formatted(
                        sortField.getSqlColumn(),
                        sortDirection.getSqlKeyword(),
                        tieBreaker
                );

        MapSqlParameterSource parameters = filterParameters(filter)
                .addValue("size", size, Types.INTEGER)
                .addValue("offset", offset, Types.BIGINT);

        return namedParameterJdbcTemplate.query(
                sql,
                parameters,
                this::toCustomerRiskPrediction
        );
    }

    public long countAll(CustomerRiskFilter filter) {
        String sql = """
                select count(*)
                from analytics.fact_customer_risk_prediction
                where (
                    :riskBand is null
                    or macro_adjusted_risk_band = :riskBand
                )
                and (
                    :recommendation is null
                    or macro_adjusted_recommendation = :recommendation
                )
                and (
                    :minProbability is null
                    or macro_adjusted_default_probability >= :minProbability
                )
                and (
                    :maxProbability is null
                    or macro_adjusted_default_probability <= :maxProbability
                )
                and (:minAge is null or age >= :minAge)
                and (:maxAge is null or age <= :maxAge)
                and (
                    :minLimitBalance is null
                    or limit_bal >= :minLimitBalance
                )
                and (
                    :maxLimitBalance is null
                    or limit_bal <= :maxLimitBalance
                )
                """;

        Long count = namedParameterJdbcTemplate.queryForObject(
                sql,
                filterParameters(filter),
                Long.class
        );

        return count == null ? 0 : count;
    }

    private MapSqlParameterSource filterParameters(
            CustomerRiskFilter filter
    ) {
        return new MapSqlParameterSource()
                .addValue("riskBand", filter.getRiskBand(), Types.VARCHAR)
                .addValue(
                        "recommendation",
                        filter.getRecommendation(),
                        Types.VARCHAR
                )
                .addValue(
                        "minProbability",
                        filter.getMinProbability(),
                        Types.DOUBLE
                )
                .addValue(
                        "maxProbability",
                        filter.getMaxProbability(),
                        Types.DOUBLE
                )
                .addValue("minAge", filter.getMinAge(), Types.INTEGER)
                .addValue("maxAge", filter.getMaxAge(), Types.INTEGER)
                .addValue(
                        "minLimitBalance",
                        filter.getMinLimitBalance(),
                        Types.DOUBLE
                )
                .addValue(
                        "maxLimitBalance",
                        filter.getMaxLimitBalance(),
                        Types.DOUBLE
                );
    }
}
