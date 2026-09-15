package com.caliper.risk.monitoring.service.impl;

import com.caliper.risk.monitoring.dto.MonitoringAlertResponse;
import com.caliper.risk.monitoring.dto.MonitoringOverviewResponse;
import com.caliper.risk.monitoring.repository.MonitoringAlertRepository;
import com.caliper.risk.monitoring.service.MonitoringAlertService;
import org.springframework.stereotype.Service;

@Service
public class MonitoringAlertServiceImpl implements MonitoringAlertService {

    private final MonitoringAlertRepository repository;

    public MonitoringAlertServiceImpl(MonitoringAlertRepository repository) {
        this.repository = repository;
    }

    @Override
    public MonitoringOverviewResponse overview(String severity) {
        repository.refreshGeneratedAlerts();
        return new MonitoringOverviewResponse(repository.summarizeOpen(), repository.findAll(severity));
    }

    @Override
    public MonitoringAlertResponse acknowledge(long alertId, String email) {
        return repository.acknowledge(alertId, email);
    }
}
