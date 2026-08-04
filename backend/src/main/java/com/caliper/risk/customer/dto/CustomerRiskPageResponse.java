package com.caliper.risk.customer.dto;

import java.util.List;

public class CustomerRiskPageResponse {

    private final List<CustomerRiskPredictionResponse> customers;
    private final int page;
    private final int size;
    private final long totalCustomers;
    private final int totalPages;

    public CustomerRiskPageResponse(
            List<CustomerRiskPredictionResponse> customers,
            int page,
            int size,
            long totalCustomers,
            int totalPages
    ) {
        this.customers = customers;
        this.page = page;
        this.size = size;
        this.totalCustomers = totalCustomers;
        this.totalPages = totalPages;
    }

    public List<CustomerRiskPredictionResponse> getCustomers() {
        return customers;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }

    public long getTotalCustomers() {
        return totalCustomers;
    }

    public int getTotalPages() {
        return totalPages;
    }
}
