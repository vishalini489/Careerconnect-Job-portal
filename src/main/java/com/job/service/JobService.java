package com.job.service;

import com.job.designpatterns.strategy.JobSortContext;
import com.job.dto.JobRequestDTO;
import com.job.dto.JobResponseDTO;
import com.job.entity.Employer;
import com.job.entity.Job;
import com.job.enums.JobStatus;
import com.job.enums.JobType;
import com.job.enums.SortType;
import com.job.enums.WorkMode;
import com.job.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;
    private final JobSortContext jobSortContext;

    public List<JobResponseDTO> getAllJobs() {
        return jobRepository.findAll().stream()
                .map(this::mapToDTO)
                .toList();
    }

    public JobResponseDTO getJob(Long id) {
        return mapToDTO(findJobById(id));
    }

    public JobResponseDTO createJob(JobRequestDTO dto, Employer employer) {
        Job job = new Job();
        copyFields(dto, job);
        job.setStatus(JobStatus.ACTIVE);
        job.setEmployer(employer);
        return mapToDTO(jobRepository.save(job));
    }

    public JobResponseDTO updateJob(Long jobId, Employer employer, JobRequestDTO dto) {
        Job job = findJobById(jobId);
        ensureOwnership(job, employer);
        copyFields(dto, job);
        return mapToDTO(jobRepository.save(job));
    }

    public void deleteJob(Long jobId, Employer employer) {
        Job job = findJobById(jobId);
        ensureOwnership(job, employer);
        jobRepository.delete(job);
    }

    public List<JobResponseDTO> getJobsForEmployer(Employer employer) {
        return jobRepository.findByEmployer(employer).stream()
                .map(this::mapToDTO)
                .toList();
    }

    public List<JobResponseDTO> searchByTitle(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return List.of();
        }
        return jobRepository.findByTitleContainingIgnoreCase(keyword).stream()
                .map(this::mapToDTO)
                .toList();
    }

    public List<JobResponseDTO> searchByType(JobType type) {
        if (type == null) {
            return List.of();
        }
        return jobRepository.findByType(type).stream()
                .map(this::mapToDTO)
                .toList();
    }

    public List<JobResponseDTO> filterJobs(String keyword,
                                           String location,
                                           String type,
                                           String workMode,
                                           String sortType) {
        JobType typeEnum = parseJobType(type);
        WorkMode workModeEnum = parseWorkMode(workMode);
        SortType sortEnum = parseSortType(sortType);

        String normalizedKeyword = StringUtils.hasText(keyword)
                ? keyword.trim().toLowerCase(Locale.ROOT)
                : null;
        String normalizedLocation = StringUtils.hasText(location)
                ? location.trim().toLowerCase(Locale.ROOT)
                : null;

        List<Job> filtered = jobRepository.findAll().stream()
                .filter(job -> normalizedKeyword == null || matchesKeyword(job, normalizedKeyword))
                .filter(job -> normalizedLocation == null || matchesLocation(job, normalizedLocation))
                .filter(job -> typeEnum == null || job.getType() == typeEnum)
                .filter(job -> workModeEnum == null || job.getWorkMode() == workModeEnum)
                .collect(Collectors.toList());

        List<Job> sorted = sortEnum == null
                ? filtered.stream()
                    .sorted(Comparator.comparing(Job::getPostedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                    .toList()
                : jobSortContext.getStrategy(sortEnum).sort(filtered);

        return sorted.stream()
                .map(this::mapToDTO)
                .toList();
    }

    public JobResponseDTO toResponse(Job job) {
        return mapToDTO(job);
    }

    public Job findJobById(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found"));
    }

    private void ensureOwnership(Job job, Employer employer) {
        if (!job.getEmployer().getId().equals(employer.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not allowed to modify this job");
        }
    }

    private void copyFields(JobRequestDTO dto, Job job) {
        job.setTitle(dto.getTitle());
        job.setDescription(dto.getDescription());
        job.setLocation(dto.getLocation());
        job.setType(dto.getType());
        job.setWorkMode(dto.getWorkMode());
        job.setSalary(dto.getSalary());
        job.setResponsibilities(new ArrayList<>(dto.getResponsibilities() == null ? List.of() : dto.getResponsibilities()));
        job.setRequiredSkills(new ArrayList<>(dto.getRequiredSkills() == null ? List.of() : dto.getRequiredSkills()));
        job.setScreeningQuestions(new ArrayList<>(dto.getScreeningQuestions() == null ? List.of() : dto.getScreeningQuestions()));
    }

    private JobResponseDTO mapToDTO(Job job) {
        JobResponseDTO dto = new JobResponseDTO();
        dto.setId(job.getId());
        dto.setTitle(job.getTitle());
        dto.setDescription(job.getDescription());
        dto.setLocation(job.getLocation());
        dto.setType(job.getType());
        dto.setWorkMode(job.getWorkMode());
        dto.setSalary(job.getSalary());
        dto.setStatus(job.getStatus());
        dto.setEmployerName(job.getEmployer().getCompanyName());
        dto.setProfilePicture(job.getEmployer().getProfilePictureFileName());
        dto.setPostedAt(job.getPostedAt());
        dto.setResponsibilities(List.copyOf(job.getResponsibilities() == null ? List.of() : job.getResponsibilities()));
        dto.setRequiredSkills(List.copyOf(job.getRequiredSkills() == null ? List.of() : job.getRequiredSkills()));
        dto.setScreeningQuestions(List.copyOf(job.getScreeningQuestions() == null ? List.of() : job.getScreeningQuestions()));
        return dto;
    }

    private boolean matchesKeyword(Job job, String keyword) {
        return (job.getTitle() != null && job.getTitle().toLowerCase(Locale.ROOT).contains(keyword))
                || (job.getDescription() != null && job.getDescription().toLowerCase(Locale.ROOT).contains(keyword))
                || (job.getRequiredSkills() != null && job.getRequiredSkills().stream()
                        .anyMatch(skill -> skill != null && skill.toLowerCase(Locale.ROOT).contains(keyword)));
    }

    private boolean matchesLocation(Job job, String locationKeyword) {
        return job.getLocation() != null
                && job.getLocation().toLowerCase(Locale.ROOT).contains(locationKeyword);
    }

    private JobType parseJobType(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        String normalized = value.trim()
                .toUpperCase(Locale.ROOT)
                .replaceAll("[\\s-]+", "_");
        try {
            return JobType.valueOf(normalized);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private WorkMode parseWorkMode(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        String normalized = value.trim()
                .toUpperCase(Locale.ROOT)
                .replaceAll("[\\s-]+", "_");
        try {
            return WorkMode.valueOf(normalized);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private SortType parseSortType(String value) {
        if (!StringUtils.hasText(value)) return SortType.DATE;
        try {
            return SortType.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return SortType.DATE;
        }
    }
}
