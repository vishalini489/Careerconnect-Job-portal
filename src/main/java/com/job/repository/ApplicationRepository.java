package com.job.repository;

import com.job.entity.Application;
import com.job.entity.Employer;
import com.job.entity.Job;
import com.job.entity.JobSeeker;
import com.job.enums.ApplicationStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {

    @EntityGraph(attributePaths = {"job", "job.employer", "jobSeeker"})
    @Query("""
            select a from Application a
            where a.jobSeeker.id = :jobSeekerId
            order by a.appliedAt desc
            """)
    List<Application> findDetailedByJobSeekerId(@Param("jobSeekerId") Long jobSeekerId);

    @Query("""
            select count(a) > 0 from Application a
            where a.job.id = :jobId and a.jobSeeker.id = :jobSeekerId
            """)
    boolean existsByJobIdAndJobSeekerId(@Param("jobId") Long jobId, @Param("jobSeekerId") Long jobSeekerId);

    List<Application> findByJob(Job job);

    List<Application> findByJob_Employer(Employer employer);

    List<Application> findByJob_EmployerAndStatus(Employer employer, ApplicationStatus status);

    Optional<Application> findByIdAndJobSeeker(Long id, JobSeeker jobSeeker);
}
