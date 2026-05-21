package com.job.controller;

import com.job.dto.ApplicationViewForEmployerDTO;
import com.job.entity.Employer;
import com.job.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/debug")
@RequiredArgsConstructor
public class DebugController {

    private final ApplicationService applicationService;

    @GetMapping("/employer-interviews")
    public ResponseEntity<Map<String, Object>> debugEmployerInterviews(@RequestAttribute Employer employer) {
        List<ApplicationViewForEmployerDTO> allApps = applicationService.getAllApplicationsForEmployer(employer, null);

        Map<String, Object> debugInfo = new HashMap<>();
        debugInfo.put("totalApplications", allApps.size());
        debugInfo.put("applications", allApps);

        long acceptedCount = allApps.stream()
                .filter(app -> app.getStatus().toString().equals("ACCEPTED"))
                .count();

        long withInterviewTime = allApps.stream()
                .filter(app -> app.getInterviewTime() != null)
                .count();

        debugInfo.put("acceptedCount", acceptedCount);
        debugInfo.put("withInterviewTimeCount", withInterviewTime);

        return ResponseEntity.ok(debugInfo);
    }
}
