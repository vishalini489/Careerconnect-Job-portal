package com.job.entity;

import com.job.enums.ApplicationStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Job job;

    @Enumerated(EnumType.STRING)
    private ApplicationStatus status = ApplicationStatus.PENDING;

    private LocalDateTime appliedAt;

    @ManyToOne(optional = false)
    private JobSeeker jobSeeker;

    private String resumeUrl;

    @ElementCollection
    @CollectionTable(name = "application_screening_answers", joinColumns = @JoinColumn(name = "application_id"))
    @Column(name = "answer")
    private List<String> screeningAnswers = new ArrayList<>();

    private LocalDateTime interviewTime;
    private String interviewMode; // "ONLINE" or "OFFLINE"
    private String interviewLink;
    private String interviewLocation;
}
