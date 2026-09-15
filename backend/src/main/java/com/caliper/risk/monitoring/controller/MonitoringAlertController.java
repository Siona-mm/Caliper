package com.caliper.risk.monitoring.controller;

import com.caliper.risk.monitoring.dto.MonitoringAlertResponse;
import com.caliper.risk.monitoring.dto.MonitoringOverviewResponse;
import com.caliper.risk.monitoring.service.MonitoringAlertService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MonitoringAlertController {

    private final MonitoringAlertService service;

    public MonitoringAlertController(MonitoringAlertService service) {
        this.service = service;
    }

    @GetMapping("/api/monitoring/alerts")
    public MonitoringOverviewResponse overview(@RequestParam(required = false) String severity) {
        return service.overview(severity);
    }

    @PostMapping("/api/monitoring/alerts/{alertId}/acknowledge")
    public MonitoringAlertResponse acknowledge(@PathVariable long alertId, Authentication authentication) {
        return service.acknowledge(alertId, authentication.getName());
    }
}
