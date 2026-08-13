package com.caliper.risk.pipeline.service.impl;

import com.caliper.risk.pipeline.dto.PipelineRunResponse;
import com.caliper.risk.pipeline.repository.PipelineRunRepository;
import com.caliper.risk.pipeline.service.PipelineRunService;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PipelineRunServiceImpl implements PipelineRunService {

    private final PipelineRunRepository pipelineRunRepository;

    public PipelineRunServiceImpl(PipelineRunRepository pipelineRunRepository){
        this.pipelineRunRepository = pipelineRunRepository;
    }

    @Override
    public List<PipelineRunResponse> findAll() {
        return pipelineRunRepository.findAll();
    }
}
