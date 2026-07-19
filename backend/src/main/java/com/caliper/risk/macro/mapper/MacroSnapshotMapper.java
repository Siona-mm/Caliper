package com.caliper.risk.macro.mapper;

import com.caliper.risk.macro.dto.MacroSnapshotResponse;
import com.caliper.risk.macro.model.MacroSnapshot;

import org.springframework.stereotype.Component;

@Component
public class MacroSnapshotMapper {

    public MacroSnapshotResponse toResponse(MacroSnapshot snapshot) {
        return new MacroSnapshotResponse(
                snapshot.getSnapshotDate(),
                snapshot.getUnemploymentRate(),
                snapshot.getGdpGrowthYoy(),
                snapshot.getInflationYoy(),
                snapshot.getFedFundsRate(),
                snapshot.getYieldCurve10y2y(),
                snapshot.getMacroScore(),
                snapshot.getMacroRegime(),
                snapshot.getMacroMultiplier()
        );
    }
}
