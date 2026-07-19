package com.caliper.risk.mapper;

import com.caliper.risk.dto.response.RiskDistributionResponse;
import com.caliper.risk.model.RiskDistribution;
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
