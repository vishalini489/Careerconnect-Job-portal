package com.job.config;

import com.job.entity.Employer;
import com.job.entity.Job;
import com.job.enums.JobStatus;
import com.job.enums.JobType;
import com.job.enums.Role;
import com.job.enums.WorkMode;
import com.job.repository.EmployerRepository;
import com.job.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final EmployerRepository employerRepository;
    private final JobRepository jobRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (employerRepository.count() > 1) { // 1 because "employer_qc" might exist
            // Only seed if database is relatively empty of employers besides our test one
            // Actually, let's just check if specific companies exist.
        }

        seedCompany("Zoho_Corp", "Zoho Corporation", "Technology", "zoho_logo.png",
                List.of(
                        createJob("Java Developer", "Chennai, India", JobType.FULL_TIME, WorkMode.ONSITE,
                                "We are looking for a Java Developer with experience in Spring Boot and Microservices.",
                                List.of("Develop high-volume, low-latency applications",
                                        "Write well designed, testable, efficient code"),
                                List.of("Java", "Spring Boot", "Microservices", "SQL")),
                        createJob("UI/UX Designer", "Chennai, India", JobType.FULL_TIME, WorkMode.ONSITE,
                                "Creative UI/UX Designer providing user-centered design solutions.",
                                List.of("Create wireframes, storyboards, user flows", "Conduct user research"),
                                List.of("Figma", "Adobe XD", "User Research", "Prototyping"))));

        seedCompany("Wipro_Ltd", "Wipro", "IT Services", "wipro_logo.png",
                List.of(
                        createJob("Python Developer", "Bangalore, India", JobType.FULL_TIME, WorkMode.HYBRID,
                                "Python Developer responsible for managing the interchange of data between the server and the users.",
                                List.of("Write effective, scalable code", "Data analysis and integration"),
                                List.of("Python", "Django", "Rest API", "PostgreSQL")),
                        createJob("Data Analyst", "Hyderabad, India", JobType.FULL_TIME, WorkMode.REMOTE,
                                "Interpret data, analyze results using statistical techniques.",
                                List.of("Develop and implement data analyses",
                                        "Acquire data from primary or secondary data sources"),
                                List.of("SQL", "Python", "Tableau", "Excel"))));

        seedCompany("Cognizant_Tech", "Cognizant", "IT Services", "cognizant_logo.png",
                List.of(
                        createJob("Full Stack Developer", "Pune, India", JobType.FULL_TIME, WorkMode.ONSITE,
                                "Full Stack Developer looking after both frontend and backend development.",
                                List.of("Develop front end website architecture",
                                        "Design user interactions on web pages",
                                        "Develop back end website applications"),
                                List.of("React", "Node.js", "Java", "AWS")),
                        createJob("Test Engineer", "Chennai, India", JobType.FULL_TIME, WorkMode.HYBRID,
                                "QA Engineer to ensure the quality of our software products.",
                                List.of("Create detailed, comprehensive and well-structured test plans",
                                        "Estimate, prioritize, plan and coordinate testing activities"),
                                List.of("Selenium", "Java", "JIRA", "Testing"))));

        seedCompany("HCL_Tech", "HCLTech", "IT Services", "hcl_logo.png",
                List.of(
                        createJob("DevOps Engineer", "Noida, India", JobType.FULL_TIME, WorkMode.REMOTE,
                                "DevOps Engineer to help us build functional systems that improve customer experience.",
                                List.of("Deploy updates and fixes",
                                        "Build tools to reduce occurrences of errors and improve customer experience"),
                                List.of("Docker", "Kubernetes", "Jenkins", "AWS")),
                        createJob("Java Full Stack", "Bangalore, India", JobType.FULL_TIME, WorkMode.ONSITE,
                                "Experience in Java Full Stack development.",
                                List.of("Designing and developing APIs", "Ensuring responsiveness of applications"),
                                List.of("Java", "Angular", "Spring Boot", "Hibernate"))));
    }

    private void seedCompany(String username, String companyName, String industry, String logoFile, List<Job> jobs) {
        if (employerRepository.findByUsername(username).isPresent()) {
            return;
        }

        Employer employer = new Employer();
        employer.setName(companyName); // Just using company name as contact name for simplicity
        employer.setUsername(username);
        employer.setEmail(username.toLowerCase() + "@example.com");
        employer.setPassword(passwordEncoder.encode("password"));
        employer.setRole(Role.EMPLOYER);
        employer.setCompanyName(companyName);
        employer.setIndustry(industry);
        employer.setProfilePictureFileName(logoFile);

        Employer savedEmployer = employerRepository.save(employer);

        for (Job job : jobs) {
            job.setEmployer(savedEmployer);
            jobRepository.save(job);
        }
    }

    private Job createJob(String title, String location, JobType type, WorkMode workMode, String description,
            List<String> responsibilities, List<String> skills) {
        Job job = new Job();
        job.setTitle(title);
        job.setLocation(location);
        job.setType(type);
        job.setWorkMode(workMode);
        job.setDescription(description);
        job.setResponsibilities(responsibilities);
        job.setRequiredSkills(skills);
        job.setSalary(0.0); // Default
        job.setPostedAt(LocalDateTime.now());
        job.setStatus(JobStatus.ACTIVE);
        return job;
    }
}
