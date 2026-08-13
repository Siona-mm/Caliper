package com.caliper.risk.pipeline.repository;

import com.caliper.risk.pipeline.dto.PipelineRunResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public class PipelineRunRepository {

    private final JdbcTemplate jdbcTemplate;

    public PipelineRunRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<PipelineRunResponse> findAll() {
        String sql = """
                select
                    pipeline_run_id,
                    started_at,
                    completed_at,
                    status,
                    macro_snapshot_date,
                    model_name,
                    mlflow_run_id,
                    scenario_rows_loaded,
                    macro_snapshot_rows_loaded,
                    prediction_rows_loaded
                from analytics.fact_pipeline_run
                order by started_at desc
                """;

        return jdbcTemplate.query(
                sql,
                (resultSet, rowNumber) -> new PipelineRunResponse(
                        resultSet.getLong("pipeline_run_id"),
                        resultSet.getObject(
                                "started_at",
                                LocalDateTime.class
                        ),
                        resultSet.getObject(
                                "completed_at",
                                LocalDateTime.class
                        ),
                        resultSet.getString("status"),
                        resultSet.getObject(
                                "macro_snapshot_date",
                                LocalDate.class
                        ),
                        resultSet.getString("model_name"),
                        resultSet.getString("mlflow_run_id"),
                        resultSet.getObject(
                                "scenario_rows_loaded",
                                Integer.class
                        ),
                        resultSet.getObject(
                                "macro_snapshot_rows_loaded",
                                Integer.class
                        ),
                        resultSet.getObject(
                                "prediction_rows_loaded",
                                Integer.class
                        )
                )
        );
    }
}