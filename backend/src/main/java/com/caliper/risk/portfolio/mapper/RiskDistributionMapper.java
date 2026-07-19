package com.caliper.risk.portfolio.mapper;

import com.caliper.risk.portfolio.dto.RiskDistributionResponse;
import com.caliper.risk.portfolio.model.RiskDistribution;
import org.springframework.stereotype.Component;

@Component
public class RiskDistributionMapper {

    public RiskDistributionResponse toResponse(RiskDistribution distribution) {
        return new RiskDistributionResponse(
                distribution.getRiskBand(),
                distribution.getCustomerCount()
        );
    }
}
