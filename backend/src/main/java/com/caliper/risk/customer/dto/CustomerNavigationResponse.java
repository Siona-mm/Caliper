package com.caliper.risk.customer.dto;

public class CustomerNavigationResponse {

    private Integer previousCustomerId;
    private Integer nextCustomerId;

    public CustomerNavigationResponse(
            Integer previousCustomerId,
            Integer nextCustomerId
    ) {
        this.previousCustomerId = previousCustomerId;
        this.nextCustomerId = nextCustomerId;
    }

    public Integer getPreviousCustomerId() {
        return previousCustomerId;
    }

    public Integer getNextCustomerId() {
        return nextCustomerId;
    }
}
