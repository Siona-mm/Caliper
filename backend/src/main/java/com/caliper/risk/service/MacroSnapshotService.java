package com.caliper.risk.service;

import com.caliper.risk.dto.response.MacroSnapshotResponse;

public interface MacroSnapshotService {

    MacroSnapshotResponse findLatest();
}
