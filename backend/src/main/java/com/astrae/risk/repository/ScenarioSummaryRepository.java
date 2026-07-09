package com.astrae.risk.repository;

import com.astrae.risk.model.ScenarioSummary;

import java.util.List;

public interface ScenarioSummaryRepository {

    List<ScenarioSummary> findAll();
}