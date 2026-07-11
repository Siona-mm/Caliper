package com.caliper.risk.service.impl;

import com.caliper.risk.dto.response.ScenarioSummaryResponse;
import com.caliper.risk.mapper.ScenarioSummaryMapper;
import com.caliper.risk.repository.ScenarioSummaryRepository;
import com.caliper.risk.service.ScenarioSummaryService;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ScenarioSummaryServiceImpl implements ScenarioSummaryService {

    private final ScenarioSummaryRepository scenarioSummaryRepository;
    private final ScenarioSummaryMapper scenarioSummaryMapper;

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
