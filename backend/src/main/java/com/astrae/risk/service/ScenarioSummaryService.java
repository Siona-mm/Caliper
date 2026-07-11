package com.astrae.risk.service;

import com.astrae.risk.dto.response.ScenarioSummaryResponse;

import java.util.List;

public interface ScenarioSummaryService {

    List<ScenarioSummaryResponse> findAll();
}
