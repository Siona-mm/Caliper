package com.caliper.risk.portfolio.model;

public class RiskDistribution {

    private String riskBand;
    private int customerCount;

    public RiskDistribution(String riskBand, int customerCount) {
        this.riskBand = riskBand;
        this.customerCount = customerCount;
    }

    public String getRiskBand() {
        return riskBand;
    }

    public int getCustomerCount() {
        return customerCount;
    }
}
