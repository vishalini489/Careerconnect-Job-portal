package com.job.controller;

import com.job.dto.MetricsSummaryDTO;
import com.job.service.MetricsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/metrics")
@RequiredArgsConstructor
public class MetricsController {

    private final MetricsService metricsService;

    @GetMapping("/summary")
    public ResponseEntity<MetricsSummaryDTO> getSummary() {
        return ResponseEntity.ok(metricsService.getSummary());
    }
}
