package com.caliper.risk.repository;

import com.caliper.risk.model.ScenarioSummary;

import java.util.List;

public interface ScenarioSummaryRepository {

    List<ScenarioSummary> findAll();
}