package com.caliper.risk.modelgovernance.controller;

import com.caliper.risk.modelgovernance.dto.ModelSummaryResponse;
import com.caliper.risk.modelgovernance.dto.ModelDetailResponse;
import com.caliper.risk.modelgovernance.service.ModelGovernanceService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/models")
public class ModelGovernanceController {

    private final ModelGovernanceService service;

    public ModelGovernanceController(ModelGovernanceService service) {
        this.service = service;
    }

    @GetMapping
    public List<ModelSummaryResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{modelId}")
    public ModelDetailResponse findById(@PathVariable String modelId) {
        return service.findById(modelId);
    }
}
