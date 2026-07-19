package com.caliper.risk.macro.service;

import com.caliper.risk.macro.dto.MacroSnapshotResponse;

public interface MacroSnapshotService {

    MacroSnapshotResponse findLatest();
}
