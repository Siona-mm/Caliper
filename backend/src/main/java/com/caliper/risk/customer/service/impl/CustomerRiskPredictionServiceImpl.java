package com.caliper.risk.customer.service.impl;

import com.caliper.risk.customer.dto.CustomerRiskPredictionResponse;
import com.caliper.risk.customer.exception.CustomerNotFoundException;
import com.caliper.risk.customer.mapper.CustomerRiskPredictionMapper;
import com.caliper.risk.customer.model.CustomerRiskPrediction;
import com.caliper.risk.customer.repository.CustomerRiskPredictionRepository;
import com.caliper.risk.customer.service.CustomerRiskPredictionService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerRiskPredictionServiceImpl implements CustomerRiskPredictionService {

    private final CustomerRiskPredictionRepository customerRiskPredictionRepository;
    private final CustomerRiskPredictionMapper customerRiskPredictionMapper;

    public CustomerRiskPredictionServiceImpl(
            CustomerRiskPredictionRepository customerRiskPredictionRepository,
            CustomerRiskPredictionMapper customerRiskPredictionMapper
    ) {
        this.customerRiskPredictionRepository = customerRiskPredictionRepository;
        this.customerRiskPredictionMapper = customerRiskPredictionMapper;
    }

    @Override
    public List<CustomerRiskPredictionResponse> findTopRiskCustomers(int limit) {
        return customerRiskPredictionRepository.findTopRiskCustomers(normalizeLimit(limit))
                .stream()
                .map(customerRiskPredictionMapper::toResponse)
                .toList();
    }

    @Override
    public CustomerRiskPredictionResponse findByCustomerId(int customerId) {
        CustomerRiskPrediction prediction = customerRiskPredictionRepository.findByCustomerId(customerId);

        if (prediction == null) {
            throw new CustomerNotFoundException(customerId);
        }

        return customerRiskPredictionMapper.toResponse(prediction);
    }

    @Override
    public List<CustomerRiskPredictionResponse> findByRiskBand(String riskBand, int limit) {
        return customerRiskPredictionRepository.findByRiskBand(riskBand, normalizeLimit(limit))
                .stream()
                .map(customerRiskPredictionMapper::toResponse)
                .toList();
    }

    private int normalizeLimit(int limit) {
        return Math.min(Math.max(limit, 1), 100);
    }
}
