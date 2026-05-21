package com.job.dto;

import com.job.enums.JobStatus;
import com.job.enums.JobType;
import com.job.enums.WorkMode;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class JobResponseDTO {
    private Long id;
    private String title;
    private String description;
    private String location;
    private JobType type;
    private WorkMode workMode;
    private Double salary;
    private JobStatus status;
    private String employerName;
    private String profilePicture;
    private LocalDateTime postedAt;
    private List<String> responsibilities;
    private List<String> requiredSkills;
    private List<String> screeningQuestions;
}
