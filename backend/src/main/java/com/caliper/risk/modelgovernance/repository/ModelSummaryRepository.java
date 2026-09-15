package com.caliper.risk.modelgovernance.repository;

import com.caliper.risk.modelgovernance.dto.ModelSummaryResponse;
import com.caliper.risk.modelgovernance.dto.CalibrationPointResponse;
import com.caliper.risk.modelgovernance.dto.FeatureImportanceResponse;
import com.caliper.risk.modelgovernance.dto.ModelDetailResponse;
import com.caliper.risk.modelgovernance.dto.ModelPerformanceResponse;
import com.caliper.risk.modelgovernance.dto.ModelVersionResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class ModelSummaryRepository {

    private final JdbcTemplate jdbcTemplate;
    private final Path modelMetricsPath;
    private final Path featureImportancePath;
    private final Path calibrationReportPath;

    public ModelSummaryRepository(
            JdbcTemplate jdbcTemplate,
            @Value("${caliper.data.model-metrics-path}") String modelMetricsPath,
            @Value("${caliper.data.feature-importance-path}") String featureImportancePath,
            @Value("${caliper.data.calibration-report-path}") String calibrationReportPath
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.modelMetricsPath = Path.of(modelMetricsPath);
        this.featureImportancePath = Path.of(featureImportancePath);
        this.calibrationReportPath = Path.of(calibrationReportPath);
    }

    public ModelDetailResponse findById(String modelId) {
        ModelSummaryResponse summary = findAll().stream()
                .filter(model -> model.modelId().equals(modelId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Model not found"));
        Map<String, String> metrics = firstDataRow(modelMetricsPath);
        return new ModelDetailResponse(
                summary,
                new ModelPerformanceResponse(
                        number(metrics, "roc_auc"),
                        number(metrics, "avg_precision"),
                        number(metrics, "accuracy"),
                        number(metrics, "precision"),
                        number(metrics, "recall"),
                        number(metrics, "f1"),
                        number(metrics, "threshold"),
                        number(metrics, "cv_roc_auc_mean"),
                        number(metrics, "cv_roc_auc_std"),
                        number(metrics, "cv_brier_score"),
                        number(metrics, "cv_expected_calibration_error")
                ),
                calibrationPoints(),
                featureImportance(),
                versionHistory()
        );
    }

    public List<ModelSummaryResponse> findAll() {
        PipelineVersion pipelineVersion = latestCompletedPipeline();
        try {
            List<String> lines = Files.readAllLines(modelMetricsPath);
            if (lines.size() <= 1) return List.of();
            Map<String, Integer> headers = headerIndexes(lines.get(0));
            requireColumn(headers, "model");
            requireColumn(headers, "roc_auc");
            List<ModelSummaryResponse> models = new ArrayList<>();
            for (int index = 1; index < lines.size(); index++) {
                if (lines.get(index).isBlank()) continue;
                String[] values = lines.get(index).split(",", -1);
                String modelName = value(values, headers, "model");
                double auc = Double.parseDouble(value(values, headers, "roc_auc"));
                models.add(new ModelSummaryResponse(
                        modelName,
                        modelName,
                        pipelineVersion.version(),
                        "Active",
                        auc,
                        null,
                        pipelineVersion.completedAt(),
                        null
                ));
            }
            return models;
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read model metrics CSV", exception);
        }
    }

    private PipelineVersion latestCompletedPipeline() {
        List<PipelineVersion> versions = jdbcTemplate.query("""
                select pipeline_run_id, completed_at, mlflow_run_id
                from analytics.fact_pipeline_run
                where status = 'completed' and completed_at is not null
                order by completed_at desc
                limit 1
                """, (resultSet, rowNumber) -> {
            String mlflowRunId = resultSet.getString("mlflow_run_id");
            long pipelineRunId = resultSet.getLong("pipeline_run_id");
            String version = mlflowRunId == null || mlflowRunId.isBlank()
                    ? "pipeline-" + pipelineRunId
                    : mlflowRunId;
            return new PipelineVersion(version, resultSet.getObject("completed_at", LocalDateTime.class));
        });
        if (versions.isEmpty()) throw new IllegalStateException("No completed pipeline run is available for model governance");
        return versions.get(0);
    }

    private Map<String, Integer> headerIndexes(String headerLine) {
        String[] columns = headerLine.split(",");
        Map<String, Integer> indexes = new HashMap<>();
        for (int index = 0; index < columns.length; index++) indexes.put(columns[index].trim(), index);
        return indexes;
    }

    private void requireColumn(Map<String, Integer> headers, String column) {
        if (!headers.containsKey(column)) throw new IllegalStateException("Model metrics CSV is missing column: " + column);
    }

    private String value(String[] values, Map<String, Integer> headers, String column) {
        return values[headers.get(column)].trim();
    }

    private Map<String, String> firstDataRow(Path path) {
        try {
            List<String> lines = Files.readAllLines(path);
            if (lines.size() <= 1) throw new IllegalStateException(path.getFileName() + " has no data rows");
            Map<String, Integer> headers = headerIndexes(lines.get(0));
            String[] values = lines.get(1).split(",", -1);
            Map<String, String> row = new HashMap<>();
            headers.forEach((name, index) -> row.put(name, values[index].trim()));
            return row;
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read " + path.getFileName(), exception);
        }
    }

    private List<CalibrationPointResponse> calibrationPoints() {
        try {
            List<String> lines = Files.readAllLines(calibrationReportPath);
            if (lines.size() <= 1) return List.of();
            Map<String, Integer> headers = headerIndexes(lines.get(0));
            List<CalibrationPointResponse> points = new ArrayList<>();
            for (int index = 1; index < lines.size(); index++) {
                if (lines.get(index).isBlank()) continue;
                String[] values = lines.get(index).split(",", -1);
                points.add(new CalibrationPointResponse(
                        Integer.parseInt(value(values, headers, "bin_index")),
                        Integer.parseInt(value(values, headers, "sample_count")),
                        Double.parseDouble(value(values, headers, "mean_predicted_probability")),
                        Double.parseDouble(value(values, headers, "actual_default_rate"))
                ));
            }
            return points;
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read calibration report CSV", exception);
        }
    }

    private List<FeatureImportanceResponse> featureImportance() {
        try {
            List<String> lines = Files.readAllLines(featureImportancePath);
            if (lines.size() <= 1) return List.of();
            Map<String, Integer> headers = headerIndexes(lines.get(0));
            List<FeatureImportanceResponse> features = new ArrayList<>();
            for (int index = 1; index < lines.size(); index++) {
                if (lines.get(index).isBlank()) continue;
                String[] values = lines.get(index).split(",", -1);
                features.add(new FeatureImportanceResponse(
                        value(values, headers, "feature"),
                        Double.parseDouble(value(values, headers, "importance"))
                ));
            }
            return features;
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read feature importance CSV", exception);
        }
    }

    private List<ModelVersionResponse> versionHistory() {
        return jdbcTemplate.query("""
                select pipeline_run_id, completed_at, model_name, mlflow_run_id, status
                from analytics.fact_pipeline_run
                where status = 'completed' and completed_at is not null
                order by completed_at desc
                limit 10
                """, (resultSet, rowNumber) -> {
            String mlflowRunId = resultSet.getString("mlflow_run_id");
            long pipelineRunId = resultSet.getLong("pipeline_run_id");
            return new ModelVersionResponse(
                    mlflowRunId == null || mlflowRunId.isBlank() ? "pipeline-" + pipelineRunId : mlflowRunId,
                    resultSet.getString("model_name"),
                    resultSet.getString("status"),
                    resultSet.getObject("completed_at", LocalDateTime.class)
            );
        });
    }

    private double number(Map<String, String> row, String column) {
        String value = row.get(column);
        if (value == null || value.isBlank()) throw new IllegalStateException("Model metrics CSV is missing value: " + column);
        return Double.parseDouble(value);
    }

    private record PipelineVersion(String version, LocalDateTime completedAt) {
    }
}
