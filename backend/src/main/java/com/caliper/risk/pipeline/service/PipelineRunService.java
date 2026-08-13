package com.caliper.risk.pipeline.service;

import com.caliper.risk.pipeline.dto.PipelineRunResponse;

import java.util.List;

public interface PipelineRunService {

    List<PipelineRunResponse> findAll();
}