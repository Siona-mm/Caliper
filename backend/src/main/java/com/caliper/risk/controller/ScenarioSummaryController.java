package com.caliper.risk.controller;

import com.caliper.risk.dto.response.ScenarioSummaryResponse;
import com.caliper.risk.service.ScenarioSummaryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ScenarioSummaryController {

    private final ScenarioSummaryService scenarioSummaryService;

    public ScenarioSummaryController(ScenarioSummaryService scenarioSummaryService) {
        this.scenarioSummaryService = scenarioSummaryService;
    }

    @GetMapping("/api/risk/macro/scenarios")
    public List<ScenarioSummaryResponse> findAll() {
        return scenarioSummaryService.findAll();
    }
}