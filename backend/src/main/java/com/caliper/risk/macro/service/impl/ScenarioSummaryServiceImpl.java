package com.caliper.risk.macro.service.impl;

import com.caliper.risk.macro.dto.ScenarioSummaryResponse;
import com.caliper.risk.macro.mapper.ScenarioSummaryMapper;
import com.caliper.risk.macro.repository.ScenarioSummaryRepository;
import com.caliper.risk.macro.repository.CustomMacroScenarioRepository;
import com.caliper.risk.macro.repository.MacroScenarioPreviewRepository;
import com.caliper.risk.macro.service.ScenarioSummaryService;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ScenarioSummaryServiceImpl implements ScenarioSummaryService {

    private final ScenarioSummaryRepository scenarioSummaryRepository;
    private final ScenarioSummaryMapper scenarioSummaryMapper;
    private final CustomMacroScenarioRepository customScenarioRepository;
    private final MacroScenarioPreviewRepository previewRepository;

    public ScenarioSummaryServiceImpl(
            ScenarioSummaryRepository scenarioSummaryRepository,
            ScenarioSummaryMapper scenarioSummaryMapper,
            CustomMacroScenarioRepository customScenarioRepository,
            MacroScenarioPreviewRepository previewRepository
    ) {
        this.scenarioSummaryRepository = scenarioSummaryRepository;
        this.scenarioSummaryMapper = scenarioSummaryMapper;
        this.customScenarioRepository = customScenarioRepository;
        this.previewRepository = previewRepository;
    }

    @Override
    public List<ScenarioSummaryResponse> findAll(String ownerEmail) {
        List<ScenarioSummaryResponse> results = new java.util.ArrayList<>(scenarioSummaryRepository.findAll()
                .stream()
                .map(scenarioSummaryMapper::toResponse)
                .toList());
        customScenarioRepository.findAll(ownerEmail).forEach(scenario -> {
            var calculation = previewRepository.calculate(scenario.macroMultiplier());
            results.add(new ScenarioSummaryResponse(
                    "custom-" + scenario.scenarioId(), scenario.scenarioName(), "custom", scenario.macroMultiplier(), scenario.lastModifiedAt().toString(),
                    calculation.avgDefaultProbability(), calculation.minDefaultProbability(), calculation.maxDefaultProbability(),
                    calculation.lowCount(), calculation.mediumCount(), calculation.highCount(), calculation.criticalCount(),
                    calculation.approveCount(), calculation.reviewCount(), calculation.rejectCount(), false
            ));
        });
        return results;
    }
}
