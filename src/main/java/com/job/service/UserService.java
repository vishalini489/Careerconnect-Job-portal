package com.job.service;

import com.job.dto.JobResponseDTO;
import com.job.dto.JobSeekerProfileUpdateDTO;
import com.job.dto.EmployerProfileUpdateDTO;
import com.job.entity.Employer;
import com.job.entity.Job;
import com.job.entity.JobSeeker;
import com.job.entity.User;
import com.job.repository.JobRepository;
import com.job.repository.JobSeekerRepository;
import com.job.repository.EmployerRepository;
import com.job.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final JobSeekerRepository jobSeekerRepository;
    private final EmployerRepository employerRepository;
    private final JobService jobService;

    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }

    public JobSeeker updateJobSeekerProfile(JobSeeker jobSeeker, JobSeekerProfileUpdateDTO dto) {
        if (!jobSeeker.getUsername().equals(dto.getUsername())
                && userRepository.existsByUsername(dto.getUsername())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already in use");
        }

        jobSeeker.setName(dto.getName());
        jobSeeker.setUsername(dto.getUsername());
        jobSeeker.setEmail(dto.getEmail());
        jobSeeker.setDob(dto.getDob());

        return jobSeekerRepository.save(jobSeeker);
    }

    @Transactional(readOnly = true)
    public List<JobResponseDTO> getSavedJobs(JobSeeker jobSeeker) {
        // Explicitly re-fetch the JobSeeker to ensure the savedJobs collection is
        // initialized
        JobSeeker currentSeeker = jobSeekerRepository.findById(jobSeeker.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        return currentSeeker.getSavedJobs().stream()
                .map(jobService::toResponse)
                .toList();
    }

    @Transactional
    public void saveJob(JobSeeker jobSeeker, Long jobId) {
        // Re-fetch to ensure entity is managed and avoid LazyInitializationException
        JobSeeker currentSeeker = jobSeekerRepository.findById(jobSeeker.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found"));

        if (currentSeeker.getSavedJobs().add(job)) {
            jobSeekerRepository.save(currentSeeker);
        }
    }

    @Transactional
    public void removeSavedJob(JobSeeker jobSeeker, Long jobId) {
        // Re-fetch to ensure entity is managed
        JobSeeker currentSeeker = jobSeekerRepository.findById(jobSeeker.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found"));

        if (currentSeeker.getSavedJobs().remove(job)) {
            jobSeekerRepository.save(currentSeeker);
        }
    }

    public User updateProfilePicture(User user, String fileName) {
        user.setProfilePictureFileName(fileName);
        if (user instanceof JobSeeker jobSeeker) {
            return jobSeekerRepository.save(jobSeeker);
        }
        if (user instanceof Employer employer) {
            return employerRepository.save(employer);
        }
        return userRepository.save(user);
    }

    public JobSeeker updateResume(JobSeeker jobSeeker, String storedName, String originalName) {
        jobSeeker.setResumeFileName(storedName);
        jobSeeker.setResumeOriginalName(originalName);
        return jobSeekerRepository.save(jobSeeker);
    }

    public Employer updateEmployerProfile(Employer employer, EmployerProfileUpdateDTO dto) {
        boolean usernameChanged = !employer.getUsername().equals(dto.getUsername());
        boolean emailChanged = !employer.getEmail().equals(dto.getEmail());

        if (usernameChanged && userRepository.existsByUsername(dto.getUsername())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already in use");
        }

        if (emailChanged && userRepository.existsByEmail(dto.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already in use");
        }

        employer.setName(dto.getName());
        employer.setUsername(dto.getUsername());
        employer.setEmail(dto.getEmail());
        employer.setCompanyName(dto.getCompanyName());
        employer.setIndustry(dto.getIndustry());

        return employerRepository.save(employer);
    }

    /* Password Recovery Logic */
    private final EmailService emailService;
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    public void forgotPassword(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User with this email not found"));

        String token = java.util.UUID.randomUUID().toString();
        user.setResetPasswordToken(token);
        user.setResetPasswordTokenExpiry(java.time.LocalDateTime.now().plusMinutes(15)); // 15 mins expiry
        userRepository.save(user);

        String resetLink = "http://localhost:5173/reset-password?token=" + token;
        emailService.sendEmail(email, "Password Reset Request",
                "Click the link to reset your password: " + resetLink);
    }

    public void resetPassword(String token, String newPassword) {
        User user = userRepository.findByResetPasswordToken(token)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid token"));

        if (user.getResetPasswordTokenExpiry().isBefore(java.time.LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Token expired");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setResetPasswordToken(null);
        user.setResetPasswordTokenExpiry(null);
        userRepository.save(user);
    }
}
