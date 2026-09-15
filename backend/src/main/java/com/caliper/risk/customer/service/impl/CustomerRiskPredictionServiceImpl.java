package com.caliper.risk.customer.service.impl;

import com.caliper.risk.customer.dto.CustomerDetailResponse;
import com.caliper.risk.customer.dto.CustomerHistoryResponse;
import com.caliper.risk.customer.dto.CustomerNavigationResponse;
import com.caliper.risk.customer.dto.CustomerRiskPredictionResponse;
import com.caliper.risk.customer.dto.CustomerRiskPageResponse;
import com.caliper.risk.customer.exception.CustomerNotFoundException;
import com.caliper.risk.customer.exception.InvalidCustomerFilterException;
import com.caliper.risk.customer.exception.InvalidCustomerSortException;
import com.caliper.risk.customer.mapper.CustomerDetailMapper;
import com.caliper.risk.customer.mapper.CustomerRiskPredictionMapper;
import com.caliper.risk.customer.model.CustomerDetail;
import com.caliper.risk.customer.model.CustomerRiskFilter;
import com.caliper.risk.customer.model.CustomerRiskPrediction;
import com.caliper.risk.customer.model.CustomerRiskSortDirection;
import com.caliper.risk.customer.model.CustomerRiskSortField;
import com.caliper.risk.customer.repository.CustomerDetailRepository;
import com.caliper.risk.customer.repository.CustomerHistoryRepository;
import com.caliper.risk.customer.repository.CustomerRiskPredictionRepository;
import com.caliper.risk.customer.service.CustomerRiskPredictionService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class CustomerRiskPredictionServiceImpl implements CustomerRiskPredictionService {

    private final CustomerRiskPredictionRepository customerRiskPredictionRepository;
    private final CustomerRiskPredictionMapper customerRiskPredictionMapper;
    private final CustomerDetailRepository customerDetailRepository;
    private final CustomerDetailMapper customerDetailMapper;
    private final CustomerHistoryRepository customerHistoryRepository;

    public CustomerRiskPredictionServiceImpl(
            CustomerRiskPredictionRepository customerRiskPredictionRepository,
            CustomerRiskPredictionMapper customerRiskPredictionMapper,
            CustomerDetailRepository customerDetailRepository,
            CustomerDetailMapper customerDetailMapper,
            CustomerHistoryRepository customerHistoryRepository
    ) {
        this.customerRiskPredictionRepository = customerRiskPredictionRepository;
        this.customerRiskPredictionMapper = customerRiskPredictionMapper;
        this.customerDetailRepository = customerDetailRepository;
        this.customerDetailMapper = customerDetailMapper;
        this.customerHistoryRepository = customerHistoryRepository;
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
            CustomerRiskFilter filter,
            String sortBy,
            String sortDirection
    ) {
        int normalizedPage = Math.max(page, 0);
        int normalizedSize = normalizeLimit(size);
        CustomerRiskFilter normalizedFilter = normalizeFilter(filter);
        CustomerRiskSortField normalizedSortField =
                normalizeSortField(sortBy);
        CustomerRiskSortDirection normalizedSortDirection =
                normalizeSortDirection(sortDirection);
        long totalCustomers =
                customerRiskPredictionRepository.countAll(normalizedFilter);
        long offset = (long) normalizedPage * normalizedSize;
        int totalPages = (int) (
                (totalCustomers + normalizedSize - 1) / normalizedSize
        );

        List<CustomerRiskPredictionResponse> customers =
                customerRiskPredictionRepository.findPage(
                                normalizedFilter,
                                normalizedSize,
                                offset,
                                normalizedSortField,
                                normalizedSortDirection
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

    @Override
    public CustomerDetailResponse findCustomerDetails(int customerId) {
        CustomerDetail detail =
                customerDetailRepository.findByCustomerId(customerId);

        if (detail == null) {
            throw new CustomerNotFoundException(customerId);
        }

        return customerDetailMapper.toResponse(detail);
    }

    @Override
    public CustomerNavigationResponse findCustomerNavigation(int customerId) {
        if (customerRiskPredictionRepository.findByCustomerId(customerId) == null) {
            throw new CustomerNotFoundException(customerId);
        }

        return customerDetailRepository.findNavigation(customerId);
    }

    @Override
    public List<CustomerHistoryResponse> findHistoryByCustomerId(
            int customerId
    ) {
        CustomerRiskPrediction prediction =
                customerRiskPredictionRepository.findByCustomerId(customerId);

        if (prediction == null) {
            throw new CustomerNotFoundException(customerId);
        }

        return customerHistoryRepository.findHistoryByCustomerId(customerId);
    }

    private CustomerRiskSortField normalizeSortField(String sortBy) {
        if (sortBy == null || sortBy.isBlank()) {
            return CustomerRiskSortField.PROBABILITY;
        }

        return switch (sortBy.trim().toLowerCase(Locale.ROOT)) {
            case "probability" -> CustomerRiskSortField.PROBABILITY;
            case "customerid" -> CustomerRiskSortField.CUSTOMER_ID;
            case "age" -> CustomerRiskSortField.AGE;
            case "limitbalance" -> CustomerRiskSortField.LIMIT_BALANCE;
            default -> throw new InvalidCustomerSortException(
                    "sortBy must be probability, customerId, age, "
                    + "or limitBalance"
            );
        };
    }

    private CustomerRiskSortDirection normalizeSortDirection(
            String sortDirection
    ) {
        if (sortDirection == null || sortDirection.isBlank()) {
            return CustomerRiskSortDirection.DESC;
        }

        return switch (
                sortDirection.trim().toLowerCase(Locale.ROOT)
        ) {
            case "asc" -> CustomerRiskSortDirection.ASC;
            case "desc" -> CustomerRiskSortDirection.DESC;
            default -> throw new InvalidCustomerSortException(
                    "sortDirection must be asc or desc"
            );
        };
    }

    private CustomerRiskFilter normalizeFilter(
            CustomerRiskFilter filter
    ) {
        String riskBand = normalizeRiskBand(filter.getRiskBand());
        String recommendation = normalizeRecommendation(
                filter.getRecommendation()
        );

        validateProbability("minProbability", filter.getMinProbability());
        validateProbability("maxProbability", filter.getMaxProbability());
        validateRange(
                "probability",
                filter.getMinProbability(),
                filter.getMaxProbability()
        );

        validateAge("minAge", filter.getMinAge());
        validateAge("maxAge", filter.getMaxAge());
        validateRange("age", filter.getMinAge(), filter.getMaxAge());

        validateLimitBalance(
                "minLimitBalance",
                filter.getMinLimitBalance()
        );
        validateLimitBalance(
                "maxLimitBalance",
                filter.getMaxLimitBalance()
        );
        validateRange(
                "limit balance",
                filter.getMinLimitBalance(),
                filter.getMaxLimitBalance()
        );

        return new CustomerRiskFilter(
                riskBand,
                recommendation,
                filter.getMinProbability(),
                filter.getMaxProbability(),
                filter.getMinAge(),
                filter.getMaxAge(),
                filter.getMinLimitBalance(),
                filter.getMaxLimitBalance()
        );
    }

    private String normalizeRiskBand(String riskBand) {
        if (riskBand == null || riskBand.isBlank()) {
            return null;
        }

        return switch (riskBand.trim().toLowerCase(Locale.ROOT)) {
            case "low" -> "Low";
            case "medium" -> "Medium";
            case "high" -> "High";
            case "critical" -> "Critical";
            default -> throw new InvalidCustomerFilterException(
                    "riskBand must be Low, Medium, High, or Critical"
            );
        };
    }

    private String normalizeRecommendation(String recommendation) {
        if (recommendation == null || recommendation.isBlank()) {
            return null;
        }

        return switch (
                recommendation.trim().toLowerCase(Locale.ROOT)
        ) {
            case "approve" -> "Approve";
            case "review" -> "Review";
            case "reject" -> "Reject";
            default -> throw new InvalidCustomerFilterException(
                    "recommendation must be Approve, Review, or Reject"
            );
        };
    }

    private void validateProbability(String name, Double value) {
        if (
                value != null
                && (
                    !Double.isFinite(value)
                    || value < 0
                    || value > 1
                )
        ) {
            throw new InvalidCustomerFilterException(
                    name + " must be between 0 and 1"
            );
        }
    }

    private void validateAge(String name, Integer value) {
        if (value != null && (value < 0 || value > 120)) {
            throw new InvalidCustomerFilterException(
                    name + " must be between 0 and 120"
            );
        }
    }

    private void validateLimitBalance(String name, Double value) {
        if (
                value != null
                && (!Double.isFinite(value) || value < 0)
        ) {
            throw new InvalidCustomerFilterException(
                    name + " must be zero or greater"
            );
        }
    }

    private <T extends Comparable<T>> void validateRange(
            String name,
            T minimum,
            T maximum
    ) {
        if (minimum != null && maximum != null && minimum.compareTo(maximum) > 0) {
            throw new InvalidCustomerFilterException(
                    "minimum " + name + " cannot exceed maximum " + name
            );
        }
    }

    private int normalizeLimit(int limit) {
        return Math.min(Math.max(limit, 1), 100);
    }
}
