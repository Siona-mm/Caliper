package com.caliper.risk.mapper;

import com.caliper.risk.dto.response.CustomerRiskPredictionResponse;
import com.caliper.risk.model.CustomerRiskPrediction;
import org.springframework.stereotype.Component;

@Component
public class CustomerRiskPredictionMapper {

    public CustomerRiskPredictionResponse toResponse(CustomerRiskPrediction prediction) {
        return new CustomerRiskPredictionResponse(
                prediction.getCustomerId(),
                prediction.getLimitBal(),
                prediction.getAge(),
                prediction.getActualDefaultNextMonth(),
                prediction.getBaseDefaultProbability(),
                prediction.getRiskBand(),
                prediction.getDecisionRecommendation(),
                prediction.getMacroRegime(),
                prediction.getMacroScore(),
                prediction.getMacroMultiplier(),
                prediction.getMacroAdjustedDefaultProbability(),
                prediction.getMacroPdChange(),
                prediction.getMacroAdjustedRiskBand(),
                prediction.getMacroAdjustedRecommendation(),
                prediction.getBaselineDefaultProbability(),
                prediction.getRecoveryDefaultProbability(),
                prediction.getMildStressDefaultProbability(),
                prediction.getSevereStressDefaultProbability()
        );
    }
}