package com.job.dto;

import lombok.Value;

@Value
public class MetricsSummaryDTO {
    long totalJobs;
    long totalApplications;
    long totalEmployers;
    long totalJobSeekers;
}
