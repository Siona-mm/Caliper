package com.caliper.risk.macro.service.impl;

import com.caliper.risk.macro.dto.MacroSnapshotResponse;
import com.caliper.risk.macro.mapper.MacroSnapshotMapper;
import com.caliper.risk.macro.repository.MacroSnapshotRepository;
import com.caliper.risk.macro.service.MacroSnapshotService;

import org.springframework.stereotype.Service;

@Service
public class MacroSnapshotServiceImpl implements MacroSnapshotService {

    private final MacroSnapshotRepository macroSnapshotRepository;
    private final MacroSnapshotMapper macroSnapshotMapper;

    public MacroSnapshotServiceImpl(
            MacroSnapshotRepository macroSnapshotRepository,
            MacroSnapshotMapper macroSnapshotMapper
    ) {
        this.macroSnapshotRepository = macroSnapshotRepository;
        this.macroSnapshotMapper = macroSnapshotMapper;
    }

    @Override
    public MacroSnapshotResponse findLatest() {
        return macroSnapshotMapper.toResponse(macroSnapshotRepository.findLatest());
    }
}
