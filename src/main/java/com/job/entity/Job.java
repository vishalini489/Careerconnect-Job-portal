package com.job.entity;

import com.job.enums.JobStatus;
import com.job.enums.JobType;
import com.job.enums.WorkMode;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(length = 4000)
    private String description;

    private String location;

    @Enumerated(EnumType.STRING)
    private JobType type;

    @Enumerated(EnumType.STRING)
    private WorkMode workMode;

    private Double salary;

    @Enumerated(EnumType.STRING)
    private JobStatus status;

    @ElementCollection
    @CollectionTable(name = "job_responsibilities", joinColumns = @JoinColumn(name = "job_id"))
    @Column(name = "responsibility")
    private List<String> responsibilities = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "job_required_skills", joinColumns = @JoinColumn(name = "job_id"))
    @Column(name = "skill")
    private List<String> requiredSkills = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "job_screening_questions", joinColumns = @JoinColumn(name = "job_id"))
    @Column(name = "question")
    private List<String> screeningQuestions = new ArrayList<>();

    private LocalDateTime postedAt;

    @ManyToOne
    @JoinColumn(name = "employer_id")
    private Employer employer;

    @PrePersist
    public void onCreate() {
        this.postedAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = JobStatus.ACTIVE;
        }
    }

    @PreUpdate
    public void onUpdate() {
        if (this.postedAt == null) {
            this.postedAt = LocalDateTime.now();
        }
    }
}
