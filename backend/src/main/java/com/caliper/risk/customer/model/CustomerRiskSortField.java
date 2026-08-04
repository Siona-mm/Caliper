package com.caliper.risk.customer.model;

public enum CustomerRiskSortField {

    PROBABILITY("macro_adjusted_default_probability"),
    CUSTOMER_ID("customer_id"),
    AGE("age"),
    LIMIT_BALANCE("limit_bal");

    private final String sqlColumn;

    CustomerRiskSortField(String sqlColumn) {
        this.sqlColumn = sqlColumn;
    }

    public String getSqlColumn() {
        return sqlColumn;
    }
}
