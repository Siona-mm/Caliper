package com.caliper.risk.macro.repository;

import com.caliper.risk.macro.model.MacroSnapshot;

import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class CsvMacroSnapshotRepository implements MacroSnapshotRepository {

    private final Path macroSnapshotPath;

    public CsvMacroSnapshotRepository() {
        this(Path.of("..", "ml_pipeline", "data", "processed", "latest_macro_snapshot.csv"));
    }

    public CsvMacroSnapshotRepository(Path macroSnapshotPath) {
        this.macroSnapshotPath = macroSnapshotPath;
    }

    @Override
    public MacroSnapshot findLatest() {
        try {
            List<String> lines = Files.readAllLines(macroSnapshotPath);

            if (lines.size() <= 1) {
                throw new IllegalStateException("Macro snapshot CSV has no data rows");
            }

            Map<String, Integer> headerIndexes = buildHeaderIndexes(lines.get(0));

            return toMacroSnapshot(lines.get(1), headerIndexes);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read macro snapshot CSV", exception);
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

    private MacroSnapshot toMacroSnapshot(
            String line,
            Map<String, Integer> headerIndexes
    ) {
        String[] values = line.split(",");

        return new MacroSnapshot(
                getString(values, headerIndexes, "snapshot_date"),
                getDouble(values, headerIndexes, "unemployment_rate"),
                getDouble(values, headerIndexes, "gdp_growth_yoy"),
                getDouble(values, headerIndexes, "inflation_yoy"),
                getDouble(values, headerIndexes, "fed_funds_rate"),
                getDouble(values, headerIndexes, "yield_curve_10y2y"),
                getDouble(values, headerIndexes, "macro_score"),
                getString(values, headerIndexes, "macro_regime"),
                getDouble(values, headerIndexes, "macro_multiplier")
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
}
