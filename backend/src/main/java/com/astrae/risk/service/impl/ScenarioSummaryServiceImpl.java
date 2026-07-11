package com.astrae.risk.service.impl;

import com.astrae.risk.dto.response.ScenarioSummaryResponse;
import com.astrae.risk.mapper.ScenarioSummaryMapper;
import com.astrae.risk.repository.CsvScenarioSummaryRepository;
import com.astrae.risk.repository.ScenarioSummaryRepository;
import com.astrae.risk.service.ScenarioSummaryService;

import java.util.List;

public class ScenarioSummaryServiceImpl implements ScenarioSummaryService {

    private final ScenarioSummaryRepository scenarioSummaryRepository;
    private final ScenarioSummaryMapper scenarioSummaryMapper;

    public ScenarioSummaryServiceImpl() {
        this(new CsvScenarioSummaryRepository(), new ScenarioSummaryMapper());
    }

    public ScenarioSummaryServiceImpl(
            ScenarioSummaryRepository scenarioSummaryRepository,
            ScenarioSummaryMapper scenarioSummaryMapper
    ) {
        this.scenarioSummaryRepository = scenarioSummaryRepository;
        this.scenarioSummaryMapper = scenarioSummaryMapper;
    }

    @Override
    public List<ScenarioSummaryResponse> findAll() {
        return scenarioSummaryRepository.findAll()
                .stream()
                .map(scenarioSummaryMapper::toResponse)
                .toList();
    }
}
