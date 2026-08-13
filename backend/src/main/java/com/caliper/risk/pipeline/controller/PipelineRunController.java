package com.caliper.risk.pipeline.controller;

import com.caliper.risk.pipeline.dto.PipelineRunResponse;
import com.caliper.risk.pipeline.service.PipelineRunService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class PipelineRunController {

    private final PipelineRunService pipelineRunService;

    public PipelineRunController(PipelineRunService pipelineRunService){
        this.pipelineRunService = pipelineRunService;
    }

    @GetMapping("/api/pipeline/runs")
    public List<PipelineRunResponse> findAll(){
        return pipelineRunService.findAll();
    }

}