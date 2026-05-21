package com.job.service;

import com.job.designpatterns.Observer.ApplicationObserver;
import com.job.dto.ApplicationRequestDTO;
import com.job.dto.ApplicationResponseDTO;
import com.job.dto.ApplicationStatusUpdateDTO;
import com.job.dto.ApplicationViewForEmployerDTO;
import com.job.entity.Application;
import com.job.entity.Employer;
import com.job.entity.Job;
import com.job.entity.JobSeeker;
import com.job.enums.ApplicationStatus;
import com.job.repository.ApplicationRepository;
import com.job.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final List<ApplicationObserver> observers;

    public ApplicationResponseDTO applyToJob(ApplicationRequestDTO dto, JobSeeker jobSeeker) {
        Job job = jobRepository.findById(dto.getJobId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found"));

        if (applicationRepository.existsByJobIdAndJobSeekerId(job.getId(), jobSeeker.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Already applied to this job");
        }

        Application application = new Application();
        application.setJob(job);
        application.setJobSeeker(jobSeeker);
        application.setResumeUrl(dto.getResumeUrl());
        application.setAppliedAt(LocalDateTime.now());
        application.setStatus(ApplicationStatus.PENDING);
        application.setScreeningAnswers(dto.getScreeningAnswers());

        return mapToDTO(applicationRepository.save(application));
    }

    public List<ApplicationResponseDTO> getApplicationsForJobSeeker(JobSeeker jobSeeker) {
        return applicationRepository.findDetailedByJobSeekerId(jobSeeker.getId()).stream()
                .map(this::mapToDTO)
                .toList();
    }

    public ApplicationResponseDTO getApplicationForJobSeeker(Long id, JobSeeker jobSeeker) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found"));
        if (!application.getJobSeeker().getId().equals(jobSeeker.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Unauthorized");
        }
        return mapToDTO(application);
    }

    public void withdrawApplication(Long id, JobSeeker jobSeeker) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found"));
        if (!application.getJobSeeker().getId().equals(jobSeeker.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Unauthorized");
        }
        applicationRepository.delete(application);
    }

    public boolean hasUserAppliedToJob(Long jobId, JobSeeker jobSeeker) {
        return applicationRepository.existsByJobIdAndJobSeekerId(jobId, jobSeeker.getId());
    }

    public List<ApplicationViewForEmployerDTO> getAllApplicationsForEmployer(Employer employer,
            ApplicationStatus status) {
        List<Application> applications = (status == null)
                ? applicationRepository.findByJob_Employer(employer)
                : applicationRepository.findByJob_EmployerAndStatus(employer, status);
        return applications.stream()
                .map(this::mapToEmployerDTO)
                .toList();
    }

    public ApplicationViewForEmployerDTO getApplicationForEmployer(Long id, Employer employer) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found"));
        ensureOwnership(application, employer);
        return mapToEmployerDTO(application);
    }

    public List<ApplicationViewForEmployerDTO> getApplicationsForJob(Long jobId, Employer employer) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found"));
        if (!job.getEmployer().getId().equals(employer.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Unauthorized");
        }
        return applicationRepository.findByJob(job).stream()
                .map(this::mapToEmployerDTO)
                .toList();
    }

    public void updateApplicationStatus(Long applicationId, ApplicationStatusUpdateDTO dto, Employer employer) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found"));
        ensureOwnership(application, employer);

        application.setStatus(dto.getStatus());

        if (dto.getInterviewTime() != null && !dto.getInterviewTime().isEmpty()) {
            try {
                // Better parsing for ISO strings like 2026-02-14T19:42:00.000Z
                String t = dto.getInterviewTime();
                if (t.contains("Z"))
                    t = t.substring(0, t.indexOf("."));
                application.setInterviewTime(LocalDateTime.parse(t));
                System.out.println("Set interview time to: " + application.getInterviewTime());
            } catch (Exception e) {
                try {
                    application.setInterviewTime(LocalDateTime.parse(dto.getInterviewTime(),
                            java.time.format.DateTimeFormatter.ISO_DATE_TIME));
                } catch (Exception e2) {
                    System.err.println("Failed to parse date: " + dto.getInterviewTime());
                }
            }
        }

        if (dto.getInterviewMode() != null)
            application.setInterviewMode(dto.getInterviewMode());
        if (dto.getInterviewLink() != null)
            application.setInterviewLink(dto.getInterviewLink());
        if (dto.getInterviewLocation() != null)
            application.setInterviewLocation(dto.getInterviewLocation());

        applicationRepository.save(application);
        notifyObservers(application.getJobSeeker(), application);
    }

    private void ensureOwnership(Application application, Employer employer) {
        if (!application.getJob().getEmployer().getId().equals(employer.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Unauthorized");
        }
    }

    private void notifyObservers(JobSeeker jobSeeker, Application application) {
        observers.forEach(observer -> observer.notify(jobSeeker, application));
    }

    private ApplicationResponseDTO mapToDTO(Application application) {
        ApplicationResponseDTO dto = new ApplicationResponseDTO();
        dto.setApplicationId(application.getId());
        dto.setUsername(application.getJobSeeker().getUsername());
        dto.setResumeUrl(application.getResumeUrl());
        dto.setStatus(application.getStatus());
        dto.setAppliedAt(application.getAppliedAt());
        dto.setJobTitle(application.getJob().getTitle());
        // Map screening answers from List to Map
        java.util.Map<String, String> answersMap = new java.util.HashMap<>();
        List<String> questions = application.getJob().getScreeningQuestions();
        List<String> answers = application.getScreeningAnswers();

        if (questions != null && answers != null) {
            for (int i = 0; i < Math.min(questions.size(), answers.size()); i++) {
                answersMap.put(questions.get(i), answers.get(i));
            }
        }
        dto.setScreeningAnswers(answersMap);

        dto.setInterviewTime(application.getInterviewTime());
        dto.setInterviewMode(application.getInterviewMode());
        dto.setInterviewLink(application.getInterviewLink());
        dto.setInterviewLocation(application.getInterviewLocation());

        Job job = application.getJob();
        Employer emp = job.getEmployer();
        dto.setCompanyName(emp.getCompanyName());
        dto.setCompanyLogoUrl(emp.getProfilePictureFileName());
        dto.setLocation(job.getLocation());
        dto.setJobType(job.getType().toString());

        return dto;
    }

    private ApplicationViewForEmployerDTO mapToEmployerDTO(Application application) {
        JobSeeker applicant = application.getJobSeeker();
        ApplicationViewForEmployerDTO dto = new ApplicationViewForEmployerDTO();
        dto.setId(application.getId());
        dto.setApplicantUsername(applicant.getUsername());
        dto.setApplicantEmail(applicant.getEmail());
        dto.setApplicantName(applicant.getName());
        dto.setApplicantDOB(applicant.getDob());
        dto.setApplicantProfilePicture(applicant.getProfilePictureFileName());
        dto.setResumeUrl(application.getResumeUrl());
        dto.setStatus(application.getStatus());
        dto.setAppliedAt(application.getAppliedAt());
        dto.setJobTitle(application.getJob().getTitle());
        dto.setDebugVersion("v2_FIXED_FINAL");

        dto.setInterviewTime(application.getInterviewTime());
        dto.setInterviewMode(application.getInterviewMode());
        dto.setInterviewLink(application.getInterviewLink());
        dto.setInterviewLocation(application.getInterviewLocation());

        return dto;
    }
}
