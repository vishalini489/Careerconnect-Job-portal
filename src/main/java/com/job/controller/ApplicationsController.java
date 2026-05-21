package com.job.controller;

import com.job.dto.ApplicationRequestDTO;
import com.job.dto.ApplicationResponseDTO;
import com.job.dto.ApplicationStatusUpdateDTO;
import com.job.dto.ApplicationViewForEmployerDTO;
import com.job.entity.Employer;
import com.job.entity.JobSeeker;
import com.job.enums.ApplicationStatus;
import com.job.service.ApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/applications")
@RequiredArgsConstructor
public class ApplicationsController {

    private final ApplicationService applicationService;

    @PostMapping
    public ResponseEntity<ApplicationResponseDTO> applyToJob(@Valid @RequestBody ApplicationRequestDTO dto,
            @RequestAttribute JobSeeker jobSeeker) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(applicationService.applyToJob(dto, jobSeeker));
    }

    @GetMapping("/my")
    public ResponseEntity<List<ApplicationResponseDTO>> getMyApplications(@RequestAttribute JobSeeker jobSeeker) {
        return ResponseEntity.ok(applicationService.getApplicationsForJobSeeker(jobSeeker));
    }

    @GetMapping("/{applicationId}")
    public ResponseEntity<ApplicationResponseDTO> getApplication(@PathVariable Long applicationId,
            @RequestAttribute JobSeeker jobSeeker) {
        return ResponseEntity.ok(applicationService.getApplicationForJobSeeker(applicationId, jobSeeker));
    }

    @DeleteMapping("/{applicationId}")
    public ResponseEntity<Void> withdrawApplication(@PathVariable Long applicationId,
            @RequestAttribute JobSeeker jobSeeker) {
        applicationService.withdrawApplication(applicationId, jobSeeker);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/has-applied/{jobId}")
    public ResponseEntity<Boolean> hasApplied(@PathVariable Long jobId,
            @RequestAttribute JobSeeker jobSeeker) {
        return ResponseEntity.ok(applicationService.hasUserAppliedToJob(jobId, jobSeeker));
    }

    @GetMapping("/employer")
    public ResponseEntity<List<ApplicationViewForEmployerDTO>> getApplicationsForEmployer(
            @RequestAttribute Employer employer,
            @RequestParam(required = false) ApplicationStatus status) {
        return ResponseEntity.ok(applicationService.getAllApplicationsForEmployer(employer, status));
    }

    @GetMapping("/employer/{applicationId}")
    public ResponseEntity<ApplicationViewForEmployerDTO> getApplicationForEmployer(
            @PathVariable Long applicationId,
            @RequestAttribute Employer employer) {
        return ResponseEntity.ok(applicationService.getApplicationForEmployer(applicationId, employer));
    }

    @GetMapping("/job/{jobId}")
    public ResponseEntity<List<ApplicationViewForEmployerDTO>> getApplicantsForJob(
            @PathVariable Long jobId,
            @RequestAttribute Employer employer) {
        return ResponseEntity.ok(applicationService.getApplicationsForJob(jobId, employer));
    }

    @PutMapping("/{applicationId}/status")
    public ResponseEntity<Void> updateStatus(@PathVariable Long applicationId,
            @Valid @RequestBody ApplicationStatusUpdateDTO dto,
            @RequestAttribute Employer employer) {
        applicationService.updateApplicationStatus(applicationId, dto, employer);
        return ResponseEntity.noContent().build();
    }
}
