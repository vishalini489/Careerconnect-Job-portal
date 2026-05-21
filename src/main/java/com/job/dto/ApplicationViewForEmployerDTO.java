package com.job.dto;

import com.job.enums.ApplicationStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class ApplicationViewForEmployerDTO {
    private Long id;
    private String applicantUsername;
    private String applicantEmail;
    private LocalDate applicantDOB;
    private String applicantName;
    private String applicantProfilePicture;
    private String resumeUrl;
    private ApplicationStatus status;
    private LocalDateTime appliedAt;
    private String jobTitle;
    private String debugVersion = "v2_fixed";

    // Interview scheduling details
    @com.fasterxml.jackson.annotation.JsonFormat(shape = com.fasterxml.jackson.annotation.JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime interviewTime;
    private String interviewMode;
    private String interviewLink;
    private String interviewLocation;
}
