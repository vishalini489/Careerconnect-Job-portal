package com.job.controller;

import com.job.dto.ExternalJobDTO;
import com.job.service.ExternalJobService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/public-jobs")
@RequiredArgsConstructor
public class PublicJobsController {

    private final ExternalJobService externalJobService;

    @GetMapping
    public ResponseEntity<List<ExternalJobDTO>> getExternalJobs(
            @RequestParam(defaultValue = "6") int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), 20);
        return ResponseEntity.ok(externalJobService.fetchJobs(safeLimit));
    }
}
