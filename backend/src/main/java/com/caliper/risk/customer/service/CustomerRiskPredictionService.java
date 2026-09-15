package com.caliper.risk.customer.service;

import com.caliper.risk.customer.dto.CustomerDetailResponse;
import com.caliper.risk.customer.dto.CustomerHistoryResponse;
import com.caliper.risk.customer.dto.CustomerNavigationResponse;
import com.caliper.risk.customer.dto.CustomerRiskPageResponse;
import com.caliper.risk.customer.dto.CustomerRiskPredictionResponse;
import com.caliper.risk.customer.model.CustomerRiskFilter;

import java.util.List;

public interface CustomerRiskPredictionService {

    List<CustomerRiskPredictionResponse> findTopRiskCustomers(int limit);

    List<CustomerRiskPredictionResponse> findByRiskBand(String riskBand, int limit);

    CustomerRiskPredictionResponse findByCustomerId(int customerId);

    CustomerRiskPageResponse findCustomers(
            int page,
            int size,
            CustomerRiskFilter filter,
            String sortBy,
            String sortDirection
    );

    CustomerDetailResponse findCustomerDetails(int customerId);

    CustomerNavigationResponse findCustomerNavigation(int customerId);

    List<CustomerHistoryResponse> findHistoryByCustomerId(int customerId);
}
