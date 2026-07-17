package com.caliper.risk.service;

import com.caliper.risk.dto.response.CustomerRiskPredictionResponse;

import java.util.List;

public interface CustomerRiskPredictionService {

    List<CustomerRiskPredictionResponse> findTopRiskCustomers(int limit);

    List<CustomerRiskPredictionResponse> findByRiskBand(String riskBand, int limit);

    CustomerRiskPredictionResponse findByCustomerId(int customerId);
}
