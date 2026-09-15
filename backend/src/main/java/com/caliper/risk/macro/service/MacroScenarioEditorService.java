package com.caliper.risk.macro.service;

import com.caliper.risk.macro.dto.MacroScenarioEditorRequest;
import com.caliper.risk.macro.dto.MacroScenarioEditorResponse;
import com.caliper.risk.macro.model.CustomMacroScenario;
import com.caliper.risk.macro.repository.CustomMacroScenarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MacroScenarioEditorService {
    private final CustomMacroScenarioRepository repository;
    private final MacroScenarioPreviewService previewService;

    public MacroScenarioEditorService(CustomMacroScenarioRepository repository, MacroScenarioPreviewService previewService) { this.repository = repository; this.previewService = previewService; }

    public MacroScenarioEditorResponse find(long id, String email) { return response(repository.findById(id, email).orElseThrow(this::notFound)); }
    public MacroScenarioEditorResponse create(MacroScenarioEditorRequest request, String email) { validate(request); return response(repository.create(request, email, previewService.multiplier(request))); }
    public MacroScenarioEditorResponse update(long id, MacroScenarioEditorRequest request, String email) { validate(request); return response(repository.update(id, request, email, previewService.multiplier(request)).orElseThrow(this::notFound)); }
    public MacroScenarioEditorResponse duplicate(long id, String email) {
        CustomMacroScenario source = repository.findById(id, email).orElseThrow(this::notFound);
        String suffix = " Copy";
        String name = source.scenarioName().substring(0, Math.min(source.scenarioName().length(), 120 - suffix.length())) + suffix;
        return response(repository.duplicate(id, email, name).orElseThrow(this::notFound));
    }
    public void archive(long id, String email) {
        if (!repository.archive(id, email)) throw notFound();
    }

    private void validate(MacroScenarioEditorRequest request) {
        if (!repository.macroRegimeExists(request.macroRegime())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "macroRegime must match an existing macro snapshot regime");
    }

    private MacroScenarioEditorResponse response(CustomMacroScenario scenario) {
        return new MacroScenarioEditorResponse(scenario.scenarioId(), scenario.scenarioName(), "custom", scenario.unemploymentRate(),
                scenario.gdpGrowthYoy(), scenario.inflationYoy(), scenario.fedFundsRate(), scenario.yieldCurve10y2y(),
                scenario.macroRegime(), scenario.lastModifiedAt().toString());
    }

    private ResponseStatusException notFound() { return new ResponseStatusException(HttpStatus.NOT_FOUND, "Custom macro scenario not found"); }
}
