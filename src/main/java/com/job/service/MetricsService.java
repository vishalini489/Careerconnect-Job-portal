package com.job.service;

import com.job.dto.MetricsSummaryDTO;
import com.job.enums.Role;
import com.job.repository.ApplicationRepository;
import com.job.repository.JobRepository;
import com.job.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MetricsService {

    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;

    public MetricsSummaryDTO getSummary() {
        long jobs = jobRepository.count();
        long applications = applicationRepository.count();
        long employers = userRepository.countByRole(Role.EMPLOYER);
        long jobSeekers = userRepository.countByRole(Role.JOB_SEEKER);

        return new MetricsSummaryDTO(jobs, applications, employers, jobSeekers);
    }
}
