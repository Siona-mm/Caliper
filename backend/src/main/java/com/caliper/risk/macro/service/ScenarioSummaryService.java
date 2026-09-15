package com.caliper.risk.macro.service;

import com.caliper.risk.macro.dto.ScenarioSummaryResponse;

import java.util.List;

public interface ScenarioSummaryService {

    List<ScenarioSummaryResponse> findAll(String ownerEmail);
}
