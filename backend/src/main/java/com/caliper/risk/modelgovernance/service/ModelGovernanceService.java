package com.caliper.risk.modelgovernance.service;

import com.caliper.risk.modelgovernance.dto.ModelSummaryResponse;
import com.caliper.risk.modelgovernance.dto.ModelDetailResponse;

import java.util.List;

public interface ModelGovernanceService {
    List<ModelSummaryResponse> findAll();
    ModelDetailResponse findById(String modelId);
}
