package com.job.dto;

import com.job.enums.Role;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;

@Value
@Builder
public class UserProfileDTO {
    Long id;
    String name;
    String username;
    String email;
    Role role;
    String profilePicture;

    // Job seeker specific
    LocalDate dob;
    String resume;
    String resumeOriginalName;

    // Employer specific
    String companyName;
    String industry;
}
