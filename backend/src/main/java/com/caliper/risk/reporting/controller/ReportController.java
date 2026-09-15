package com.caliper.risk.reporting.controller;

import com.caliper.risk.reporting.dto.CreateReportRequest;
import com.caliper.risk.reporting.dto.ReportSummaryResponse;
import com.caliper.risk.reporting.model.ReportFile;
import com.caliper.risk.reporting.service.ReportService;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final ReportService service;

    public ReportController(ReportService service) { this.service = service; }

    @GetMapping
    public List<ReportSummaryResponse> findAll() { return service.findAll(); }

    @PostMapping
    @org.springframework.web.bind.annotation.ResponseStatus(HttpStatus.CREATED)
    public ReportSummaryResponse create(@Valid @RequestBody CreateReportRequest request, Authentication authentication) {
        return service.create(request, authentication.getName());
    }

    @PostMapping("/{reportId}/rerun")
    @org.springframework.web.bind.annotation.ResponseStatus(HttpStatus.CREATED)
    public ReportSummaryResponse rerun(@PathVariable long reportId, Authentication authentication) {
        return service.rerun(reportId, authentication.getName());
    }

    @GetMapping("/{reportId}/download")
    public ResponseEntity<byte[]> download(@PathVariable long reportId) {
        ReportFile file = service.download(reportId);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment().filename(file.fileName()).build());
        return new ResponseEntity<>(file.content(), headers, HttpStatus.OK);
    }
}
