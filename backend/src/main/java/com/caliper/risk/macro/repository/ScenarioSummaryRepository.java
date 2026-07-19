package com.caliper.risk.macro.repository;

import com.caliper.risk.macro.model.ScenarioSummary;

import java.util.List;

public interface ScenarioSummaryRepository {

    List<ScenarioSummary> findAll();
}