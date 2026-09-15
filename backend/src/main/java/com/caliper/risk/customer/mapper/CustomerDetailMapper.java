package com.caliper.risk.customer.mapper;

import com.caliper.risk.customer.dto.CustomerDetailResponse;
import com.caliper.risk.customer.dto.CustomerScenarioResponse;
import com.caliper.risk.customer.model.CustomerDetail;
import org.springframework.stereotype.Component;

@Component
public class CustomerDetailMapper {

    public CustomerDetailResponse toResponse(CustomerDetail detail) {
        return new CustomerDetailResponse(
                detail.getCustomerId(),
                detail.getLimitBalance(),
                detail.getSex(),
                detail.getEducation(),
                detail.getMarriage(),
                detail.getAge(),
                detail.getActualDefaultNextMonth(),
                detail.getPredictedDefault(),
                detail.getBaseDefaultProbability(),
                detail.getBaseRiskBand(),
                detail.getBaseRecommendation(),
                detail.getMacroSnapshotDate(),
                detail.getMacroRegime(),
                detail.getMacroScore(),
                detail.getMacroMultiplier(),
                detail.getMacroAdjustedDefaultProbability(),
                detail.getMacroPdChange(),
                detail.getMacroAdjustedRiskBand(),
                detail.getMacroAdjustedRecommendation(),
                detail.getScenarios()
                        .stream()
                        .map(scenario -> new CustomerScenarioResponse(
                                scenario.getScenario(),
                                scenario.getDefaultProbability(),
                                scenario.getPdChange(),
                                scenario.getRiskBand(),
                                scenario.getRecommendation()
                        ))
                        .toList()
        );
    }
}
