package com.job.controller;

import com.job.dto.JobRequestDTO;
import com.job.dto.JobResponseDTO;
import com.job.entity.Employer;
import com.job.enums.JobType;
import com.job.enums.SortType;
import com.job.enums.WorkMode;
import com.job.service.JobService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    @GetMapping
    public ResponseEntity<List<JobResponseDTO>> getAllJobs() {
        return ResponseEntity.ok(jobService.getAllJobs());
    }

    @GetMapping("/{jobId}")
    public ResponseEntity<JobResponseDTO> getJob(@PathVariable Long jobId) {
        return ResponseEntity.ok(jobService.getJob(jobId));
    }

    @GetMapping("/search/title")
    public ResponseEntity<List<JobResponseDTO>> searchByTitle(@RequestParam String keyword) {
        return ResponseEntity.ok(jobService.searchByTitle(keyword));
    }

    @GetMapping("/search/type")
    public ResponseEntity<List<JobResponseDTO>> searchByType(@RequestParam String type) {
        JobType jobType = null;
        if (StringUtils.hasText(type)) {
            try {
                jobType = JobType.valueOf(type.toUpperCase());
            } catch (IllegalArgumentException ex) {
                return ResponseEntity.badRequest().build();
            }
        }
        return ResponseEntity.ok(jobService.searchByType(jobType));
    }

    @GetMapping("/filter")
    public ResponseEntity<List<JobResponseDTO>> filterJobs(@RequestParam(required = false) String keyword,
                                                           @RequestParam(required = false) String location,
                                                           @RequestParam(required = false) String type,
                                                           @RequestParam(required = false) String workMode,
                                                           @RequestParam(required = false) String sort) {
        return ResponseEntity.ok(jobService.filterJobs(keyword, location, type, workMode, sort));
    }

    @GetMapping("/my")
    public ResponseEntity<List<JobResponseDTO>> getEmployerJobs(@RequestAttribute Employer employer) {
        return ResponseEntity.ok(jobService.getJobsForEmployer(employer));
    }

    @PostMapping
    public ResponseEntity<JobResponseDTO> createJob(@Valid @RequestBody JobRequestDTO jobRequestDTO,
                                                    @RequestAttribute Employer employer) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(jobService.createJob(jobRequestDTO, employer));
    }

    @PutMapping("/{jobId}")
    public ResponseEntity<JobResponseDTO> updateJob(@PathVariable Long jobId,
                                                    @Valid @RequestBody JobRequestDTO jobRequestDTO,
                                                    @RequestAttribute Employer employer) {
        return ResponseEntity.ok(jobService.updateJob(jobId, employer, jobRequestDTO));
    }

    @DeleteMapping("/{jobId}")
    public ResponseEntity<Void> deleteJob(@PathVariable Long jobId,
                                          @RequestAttribute Employer employer) {
        jobService.deleteJob(jobId, employer);
        return ResponseEntity.noContent().build();
    }
}
