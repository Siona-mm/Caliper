package com.caliper.risk.pipeline.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class PipelineRunResponse {

    private final Long pipelineRunId;
    private final LocalDateTime startedAt;
    private final LocalDateTime completedAt;
    private final String status;
    private final LocalDate macroSnapshotDate;
    private final String modelName;
    private final String mlflowRunId;
    private final Integer scenarioRowsLoaded;
    private final Integer macroSnapshotRowsLoaded;
    private final Integer predictionRowsLoaded;

    public PipelineRunResponse(
            Long pipelineRunId,
            LocalDateTime startedAt,
            LocalDateTime completedAt,
            String status,
            LocalDate macroSnapshotDate,
            String modelName,
            String mlflowRunId,
            Integer scenarioRowsLoaded,
            Integer macroSnapshotRowsLoaded,
            Integer predictionRowsLoaded
    ) {
        this.pipelineRunId = pipelineRunId;
        this.startedAt = startedAt;
        this.completedAt = completedAt;
        this.status = status;
        this.macroSnapshotDate = macroSnapshotDate;
        this.modelName = modelName;
        this.mlflowRunId = mlflowRunId;
        this.scenarioRowsLoaded = scenarioRowsLoaded;
        this.macroSnapshotRowsLoaded = macroSnapshotRowsLoaded;
        this.predictionRowsLoaded = predictionRowsLoaded;
    }

    public Long getPipelineRunId() {
        return pipelineRunId;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public String getStatus() {
        return status;
    }

    public LocalDate getMacroSnapshotDate() {
        return macroSnapshotDate;
    }

    public String getModelName() {
        return modelName;
    }

    public String getMlflowRunId() {
        return mlflowRunId;
    }

    public Integer getScenarioRowsLoaded() {
        return scenarioRowsLoaded;
    }

    public Integer getMacroSnapshotRowsLoaded() {
        return macroSnapshotRowsLoaded;
    }

    public Integer getPredictionRowsLoaded() {
        return predictionRowsLoaded;
    }
}