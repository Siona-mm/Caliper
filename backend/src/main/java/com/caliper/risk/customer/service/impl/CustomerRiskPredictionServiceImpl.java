package com.caliper.risk.customer.service.impl;

import com.caliper.risk.customer.dto.CustomerRiskPredictionResponse;
import com.caliper.risk.customer.dto.CustomerRiskPageResponse;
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

    @Override
    public CustomerRiskPageResponse findCustomers(
            int page,
            int size,
            String riskBand
    ) {
        int normalizedPage = Math.max(page, 0);
        int normalizedSize = normalizeLimit(size);
        String normalizedRiskBand =
                riskBand == null || riskBand.isBlank()
                        ? null
                        : riskBand.trim();
        long totalCustomers =
                customerRiskPredictionRepository.countAll(normalizedRiskBand);
        long offset = (long) normalizedPage * normalizedSize;
        int totalPages = (int) (
                (totalCustomers + normalizedSize - 1) / normalizedSize
        );

        List<CustomerRiskPredictionResponse> customers =
                customerRiskPredictionRepository.findPage(
                                normalizedRiskBand,
                                normalizedSize,
                                offset
                        )
                        .stream()
                        .map(customerRiskPredictionMapper::toResponse)
                        .toList();

        return new CustomerRiskPageResponse(
                customers,
                normalizedPage,
                normalizedSize,
                totalCustomers,
                totalPages
        );
    }


    private int normalizeLimit(int limit) {
        return Math.min(Math.max(limit, 1), 100);
    }
}
