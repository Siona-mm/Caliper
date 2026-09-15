package com.caliper.risk.macro.controller;

import com.caliper.risk.macro.dto.MacroScenarioEditorRequest;
import com.caliper.risk.macro.dto.MacroScenarioEditorResponse;
import com.caliper.risk.macro.dto.MacroScenarioPreviewRequest;
import com.caliper.risk.macro.dto.MacroScenarioPreviewResponse;
import com.caliper.risk.macro.service.MacroScenarioEditorService;
import com.caliper.risk.macro.service.MacroScenarioPreviewService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/risk/macro/scenarios/custom")
public class MacroScenarioEditorController {
    private final MacroScenarioEditorService service;
    private final MacroScenarioPreviewService previewService;
    public MacroScenarioEditorController(MacroScenarioEditorService service, MacroScenarioPreviewService previewService) {
        this.service = service;
        this.previewService = previewService;
    }

    @GetMapping("/{id}")
    public MacroScenarioEditorResponse find(@PathVariable long id, Authentication authentication) { return service.find(id, authentication.getName()); }
    @PostMapping
    public MacroScenarioEditorResponse create(@Valid @RequestBody MacroScenarioEditorRequest request, Authentication authentication) { return service.create(request, authentication.getName()); }
    @PutMapping("/{id}")
    public MacroScenarioEditorResponse update(@PathVariable long id, @Valid @RequestBody MacroScenarioEditorRequest request, Authentication authentication) { return service.update(id, request, authentication.getName()); }
    @PostMapping("/preview")
    public MacroScenarioPreviewResponse preview(@Valid @RequestBody MacroScenarioPreviewRequest request) { return previewService.preview(request); }
    @PostMapping("/{id}/duplicate")
    public MacroScenarioEditorResponse duplicate(@PathVariable long id, Authentication authentication) { return service.duplicate(id, authentication.getName()); }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> archive(@PathVariable long id, Authentication authentication) {
        service.archive(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
