package com.caliper.risk.customer.model;

public enum CustomerRiskSortDirection {

    ASC("asc"),
    DESC("desc");

    private final String sqlKeyword;

    CustomerRiskSortDirection(String sqlKeyword) {
        this.sqlKeyword = sqlKeyword;
    }

    public String getSqlKeyword() {
        return sqlKeyword;
    }
}
