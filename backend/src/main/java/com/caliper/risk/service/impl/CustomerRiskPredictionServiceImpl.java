package com.caliper.risk.service.impl;

import com.caliper.risk.dto.response.CustomerRiskPredictionResponse;
import com.caliper.risk.mapper.CustomerRiskPredictionMapper;
import com.caliper.risk.repository.CustomerRiskPredictionRepository;
import com.caliper.risk.service.CustomerRiskPredictionService;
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
        return customerRiskPredictionRepository.findTopRiskCustomers(limit)
                .stream()
                .map(customerRiskPredictionMapper::toResponse)
                .toList();
    }

    @Override
    public CustomerRiskPredictionResponse findByCustomerId(int customerId) {
        return customerRiskPredictionMapper.toResponse(
                customerRiskPredictionRepository.findByCustomerId(customerId)
        );
    }

    @Override
    public List<CustomerRiskPredictionResponse> findByRiskBand(String riskBand, int limit) {
        return customerRiskPredictionRepository.findByRiskBand(riskBand, limit)
                .stream()
                .map(customerRiskPredictionMapper::toResponse)
                .toList();
    }
}
