package com.job.dto;

import com.job.enums.JobType;
import com.job.enums.WorkMode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class JobRequestDTO {

    @NotBlank
    private String title;

    @NotBlank
    private String description;

    @NotBlank
    private String location;

    @NotNull
    private JobType type;

    @NotNull
    private WorkMode workMode;

    private Double salary;

    private List<String> responsibilities = new ArrayList<>();

    private List<String> requiredSkills = new ArrayList<>();

    private List<String> screeningQuestions = new ArrayList<>();
}
