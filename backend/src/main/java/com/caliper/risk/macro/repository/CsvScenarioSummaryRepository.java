package com.caliper.risk.macro.repository;

import com.caliper.risk.macro.model.ScenarioSummary;

import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class CsvScenarioSummaryRepository implements ScenarioSummaryRepository {

    private final Path scenarioSummaryPath;

    public CsvScenarioSummaryRepository() {
        this(Path.of("..", "ml_pipeline", "data", "processed", "scenario_summary.csv"));
    }

    public CsvScenarioSummaryRepository(Path scenarioSummaryPath) {
        this.scenarioSummaryPath = scenarioSummaryPath;
    }

    @Override
    public List<ScenarioSummary> findAll() {
        try {
            List<String> lines = Files.readAllLines(scenarioSummaryPath);

            if (lines.size() <= 1) {
                return List.of();
            }

            Map<String, Integer> headerIndexes = buildHeaderIndexes(lines.get(0));
            List<ScenarioSummary> summaries = new ArrayList<>();

            for (int i = 1; i < lines.size(); i++) {
                if (!lines.get(i).isBlank()) {
                    summaries.add(toScenarioSummary(lines.get(i), headerIndexes));
                }
            }

            return summaries;
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read scenario summary CSV", exception);
        }
    }

    private Map<String, Integer> buildHeaderIndexes(String headerLine) {
        String[] headers = headerLine.split(",");
        Map<String, Integer> indexes = new HashMap<>();

        for (int i = 0; i < headers.length; i++) {
            indexes.put(headers[i].trim(), i);
        }

        return indexes;
    }

    private ScenarioSummary toScenarioSummary(
            String line,
            Map<String, Integer> headerIndexes
    ) {
        String[] values = line.split(",");

        return new ScenarioSummary(
                getString(values, headerIndexes, "scenario"),
                getDouble(values, headerIndexes, "avg_default_probability"),
                getDouble(values, headerIndexes, "min_default_probability"),
                getDouble(values, headerIndexes, "max_default_probability"),
                getInt(values, headerIndexes, "low_count"),
                getInt(values, headerIndexes, "medium_count"),
                getInt(values, headerIndexes, "high_count"),
                getInt(values, headerIndexes, "critical_count"),
                getInt(values, headerIndexes, "approve_count"),
                getInt(values, headerIndexes, "review_count"),
                getInt(values, headerIndexes, "reject_count")
        );
    }

    private String getString(
            String[] values,
            Map<String, Integer> headerIndexes,
            String column
    ) {
        return values[headerIndexes.get(column)].trim();
    }

    private double getDouble(
            String[] values,
            Map<String, Integer> headerIndexes,
            String column
    ) {
        return Double.parseDouble(getString(values, headerIndexes, column));
    }

    private int getInt(
            String[] values,
            Map<String, Integer> headerIndexes,
            String column
    ) {
        return Integer.parseInt(getString(values, headerIndexes, column));
    }
}
