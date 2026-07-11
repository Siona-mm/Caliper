package com.caliper.risk.service;

import com.caliper.risk.dto.response.ScenarioSummaryResponse;

import java.util.List;

public interface ScenarioSummaryService {

    List<ScenarioSummaryResponse> findAll();
}
