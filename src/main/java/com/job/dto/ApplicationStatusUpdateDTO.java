package com.job.dto;

import com.job.enums.ApplicationStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApplicationStatusUpdateDTO {

    @NotNull
    private ApplicationStatus status;

    private String interviewTime; // Changed to String for flexibility
    private String interviewMode;
    private String interviewLink;
    private String interviewLocation;
}
