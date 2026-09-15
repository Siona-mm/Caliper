package com.caliper.risk.modelgovernance.service.impl;

import com.caliper.risk.modelgovernance.dto.ModelSummaryResponse;
import com.caliper.risk.modelgovernance.dto.ModelDetailResponse;
import com.caliper.risk.modelgovernance.repository.ModelSummaryRepository;
import com.caliper.risk.modelgovernance.service.ModelGovernanceService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ModelGovernanceServiceImpl implements ModelGovernanceService {

    private final ModelSummaryRepository repository;

    public ModelGovernanceServiceImpl(ModelSummaryRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<ModelSummaryResponse> findAll() {
        return repository.findAll();
    }

    @Override
    public ModelDetailResponse findById(String modelId) {
        return repository.findById(modelId);
    }
}
