package com.caliper.risk.dto.response;

public class RiskDistributionResponse {

    private String riskBand;
    private int customerCount;

    public RiskDistributionResponse(String riskBand, int customerCount) {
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
