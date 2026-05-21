package com.job.controller;

import com.job.dto.JobResponseDTO;
import com.job.dto.JobSeekerProfileUpdateDTO;
import com.job.dto.EmployerProfileUpdateDTO;
import com.job.dto.UserProfileDTO;
import com.job.entity.Employer;
import com.job.entity.JobSeeker;
import com.job.entity.User;
import com.job.service.FileService;
import com.job.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final FileService fileService;

    @GetMapping("/me")
    public ResponseEntity<UserProfileDTO> me(@RequestAttribute("currentUser") User currentUser) {
        return ResponseEntity.ok(buildProfile(currentUser));
    }

    @PutMapping("/jobseeker/update-profile")
    public ResponseEntity<UserProfileDTO> updateProfile(@Valid @RequestBody JobSeekerProfileUpdateDTO dto,
                                                        @RequestAttribute JobSeeker jobSeeker) {
        JobSeeker updated = userService.updateJobSeekerProfile(jobSeeker, dto);
        return ResponseEntity.ok(buildProfile(updated));
    }

    @PutMapping("/employer/update-profile")
    public ResponseEntity<UserProfileDTO> updateEmployerProfile(@Valid @RequestBody EmployerProfileUpdateDTO dto,
                                                                @AuthenticationPrincipal User currentUser,
                                                                @RequestAttribute(value = "employer", required = false) Employer employer) {
        Employer effectiveEmployer = employer;
        if (effectiveEmployer == null && currentUser instanceof Employer employerUser) {
            effectiveEmployer = employerUser;
        }
        if (effectiveEmployer == null) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN, "Not an employer");
        }

        Employer updated = userService.updateEmployerProfile(effectiveEmployer, dto);
        return ResponseEntity.ok(buildProfile(updated));
    }

    @PostMapping("/upload-profile-picture")
    public ResponseEntity<UserProfileDTO> uploadProfilePicture(@RequestAttribute("currentUser") User user,
                                                               @RequestParam("file") MultipartFile file) {
        String storedName = fileService.storeProfilePicture(file);
        User updated = userService.updateProfilePicture(user, storedName);
        return ResponseEntity.ok(buildProfile(updated));
    }

    @PostMapping("/jobseeker/upload-resume")
    public ResponseEntity<String> uploadResume(@RequestAttribute JobSeeker jobSeeker,
                                               @RequestParam("file") MultipartFile file) {
        String storedName = fileService.storeResume(file);
        userService.updateResume(jobSeeker, storedName, file.getOriginalFilename());
        return ResponseEntity.ok(storedName);
    }

    @GetMapping("/saved-jobs")
    public ResponseEntity<List<JobResponseDTO>> getSavedJobs(@RequestAttribute JobSeeker jobSeeker) {
        return ResponseEntity.ok(userService.getSavedJobs(jobSeeker));
    }

    @PostMapping("/save-job/{jobId}")
    public ResponseEntity<Void> saveJob(@PathVariable Long jobId, @RequestAttribute JobSeeker jobSeeker) {
        userService.saveJob(jobSeeker, jobId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping({"/unsave-job/{jobId}", "/unsave/{jobId}"})
    public ResponseEntity<Void> unsaveJob(@PathVariable Long jobId, @RequestAttribute JobSeeker jobSeeker) {
        userService.removeSavedJob(jobSeeker, jobId);
        return ResponseEntity.noContent().build();
    }

    private UserProfileDTO buildProfile(User user) {
        UserProfileDTO.UserProfileDTOBuilder builder = UserProfileDTO.builder()
                .id(user.getId())
                .name(user.getName())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole())
                .profilePicture(user.getProfilePictureFileName());

        if (user instanceof JobSeeker jobSeeker) {
            builder.dob(jobSeeker.getDob())
                    .resume(jobSeeker.getResumeFileName())
                    .resumeOriginalName(jobSeeker.getResumeOriginalName());
        } else if (user instanceof Employer employer) {
            builder.companyName(employer.getCompanyName())
                    .industry(employer.getIndustry());
        }

        return builder.build();
    }
}
