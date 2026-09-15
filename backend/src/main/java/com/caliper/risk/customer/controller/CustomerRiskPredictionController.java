package com.caliper.risk.customer.controller;

import com.caliper.risk.customer.dto.CustomerDetailResponse;
import com.caliper.risk.customer.dto.CustomerHistoryResponse;
import com.caliper.risk.customer.dto.CustomerNavigationResponse;
import com.caliper.risk.customer.dto.CustomerRiskPageResponse;
import com.caliper.risk.customer.dto.CustomerRiskPredictionResponse;
import com.caliper.risk.customer.model.CustomerRiskFilter;
import com.caliper.risk.customer.service.CustomerRiskPredictionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class CustomerRiskPredictionController {

    private final CustomerRiskPredictionService customerRiskPredictionService;

    public CustomerRiskPredictionController(
            CustomerRiskPredictionService customerRiskPredictionService
    ) {
        this.customerRiskPredictionService = customerRiskPredictionService;
    }

    @GetMapping("/api/risk/customers")
    public CustomerRiskPageResponse findCustomers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "25") int size,
            @RequestParam(required = false) String riskBand,
            @RequestParam(required = false) String recommendation,
            @RequestParam(required = false) Double minProbability,
            @RequestParam(required = false) Double maxProbability,
            @RequestParam(required = false) Integer minAge,
            @RequestParam(required = false) Integer maxAge,
            @RequestParam(required = false) Double minLimitBalance,
            @RequestParam(required = false) Double maxLimitBalance,
            @RequestParam(defaultValue = "probability") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection
    ) {
        CustomerRiskFilter filter = new CustomerRiskFilter(
                riskBand,
                recommendation,
                minProbability,
                maxProbability,
                minAge,
                maxAge,
                minLimitBalance,
                maxLimitBalance
        );

        return customerRiskPredictionService.findCustomers(
                page,
                size,
                filter,
                sortBy,
                sortDirection
        );
    }

    @GetMapping("/api/risk/customers/high-risk")
    public List<CustomerRiskPredictionResponse> findTopRiskCustomers(
            @RequestParam(defaultValue = "25") int limit
    ) {
        return customerRiskPredictionService.findTopRiskCustomers(limit);
    }

    @GetMapping("/api/risk/customers/{customerId}")
    public CustomerDetailResponse findByCustomerId(
            @PathVariable int customerId
    ) {
        return customerRiskPredictionService.findCustomerDetails(
                customerId
        );
    }

    @GetMapping("/api/risk/customers/{customerId}/navigation")
    public CustomerNavigationResponse findCustomerNavigation(
            @PathVariable int customerId
    ) {
        return customerRiskPredictionService.findCustomerNavigation(
                customerId
        );
    }

    @GetMapping("/api/risk/customers/by-risk-band")
    public List<CustomerRiskPredictionResponse> findByRiskBand(
            @RequestParam String riskBand,
            @RequestParam(defaultValue = "25") int limit
    ) {
        return customerRiskPredictionService.findByRiskBand(riskBand, limit);
    }

    @GetMapping("/api/risk/customers/{customerId}/history")
    public List<CustomerHistoryResponse> findHistoryByCustomerId(
            @PathVariable int customerId
    ) {
        return customerRiskPredictionService.findHistoryByCustomerId(
                customerId
        );
    }
}
