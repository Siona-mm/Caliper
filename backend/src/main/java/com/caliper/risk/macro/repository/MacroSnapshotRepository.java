package com.caliper.risk.macro.repository;

import com.caliper.risk.macro.model.MacroSnapshot;

public interface MacroSnapshotRepository {

    MacroSnapshot findLatest();
}
