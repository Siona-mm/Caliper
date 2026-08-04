package com.caliper.risk.customer.service;

import com.caliper.risk.customer.dto.CustomerRiskPageResponse;
import com.caliper.risk.customer.dto.CustomerRiskPredictionResponse;

import java.util.List;

public interface CustomerRiskPredictionService {

    List<CustomerRiskPredictionResponse> findTopRiskCustomers(int limit);

    List<CustomerRiskPredictionResponse> findByRiskBand(String riskBand, int limit);

    CustomerRiskPredictionResponse findByCustomerId(int customerId);

    CustomerRiskPageResponse findCustomers(
            int page,
            int size,
            String riskBand
    );
}
