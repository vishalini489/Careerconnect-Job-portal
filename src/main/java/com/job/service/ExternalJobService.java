package com.job.service;

import com.job.dto.ExternalJobDTO;
import com.job.external.arbeitnow.ArbeitNowJob;
import com.job.external.arbeitnow.ArbeitNowResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExternalJobService {

    private static final Logger log = LoggerFactory.getLogger(ExternalJobService.class);
    private static final String API_URL = "https://arbeitnow.com/api/job-board-api";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_DATE_TIME;

    private final RestTemplate restTemplate;

    public List<ExternalJobDTO> fetchJobs(int limit) {
        try {
            ArbeitNowResponse response = restTemplate.getForObject(API_URL, ArbeitNowResponse.class);
            if (response == null || response.getData() == null) {
                return Collections.emptyList();
            }
            return response.getData().stream()
                    .limit(limit)
                    .map(this::mapToDto)
                    .collect(Collectors.toList());
        } catch (Exception ex) {
            log.warn("Failed to fetch external jobs: {}", ex.getMessage());
            return Collections.emptyList();
        }
    }

    private ExternalJobDTO mapToDto(ArbeitNowJob job) {
        return ExternalJobDTO.builder()
                .title(job.getTitle())
                .company(job.getCompanyName())
                .location(job.getLocation())
                .remote(Boolean.TRUE.equals(job.getRemote()))
                .tags(job.getTags())
                .jobTypes(job.getJobTypes())
                .url(job.getUrl())
                .postedOn(parseDate(job.getCreatedAt()))
                .build();
    }

    private LocalDate parseDate(String createdAt) {
        if (createdAt == null) {
            return null;
        }
        try {
            return LocalDate.parse(createdAt, DATE_FORMATTER);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }
}
