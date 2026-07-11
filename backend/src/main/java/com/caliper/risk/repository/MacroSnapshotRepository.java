package com.caliper.risk.repository;

import com.caliper.risk.model.MacroSnapshot;

public interface MacroSnapshotRepository {

    MacroSnapshot findLatest();
}
