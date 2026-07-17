package com.caliper.risk.controller;

import com.caliper.risk.dto.response.CustomerRiskPredictionResponse;
import com.caliper.risk.service.CustomerRiskPredictionService;
import org.springframework.web.bind.annotation.GetMapping;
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

    @GetMapping("/api/risk/customers/high-risk")
    public List<CustomerRiskPredictionResponse> findTopRiskCustomers(
            @RequestParam(defaultValue = "25") int limit
    ) {
        return customerRiskPredictionService.findTopRiskCustomers(limit);
    }
}
