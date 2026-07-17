package com.caliper.risk.controller;

import com.caliper.risk.dto.response.MacroSnapshotResponse;
import com.caliper.risk.service.MacroSnapshotService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MacroSnapshotController {

    private final MacroSnapshotService macroSnapshotService;

    public MacroSnapshotController(MacroSnapshotService macroSnapshotService) {
        this.macroSnapshotService = macroSnapshotService;
    }

    @GetMapping("/api/risk/macro/snapshot")
    public MacroSnapshotResponse findLatest() {
        return macroSnapshotService.findLatest();
    }
}
