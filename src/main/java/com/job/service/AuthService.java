package com.job.service;

import com.job.dto.AuthResponseDTO;
import com.job.dto.EmployerRegisterRequestDTO;
import com.job.dto.JobSeekerRegisterRequestDTO;
import com.job.dto.SignInRequestDTO;
import com.job.entity.Employer;
import com.job.entity.JobSeeker;
import com.job.entity.User;
import com.job.enums.Role;
import com.job.repository.EmployerRepository;
import com.job.repository.JobSeekerRepository;
import com.job.repository.UserRepository;
import com.job.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final JobSeekerRepository jobSeekerRepository;
    private final EmployerRepository employerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public void registerJobSeeker(JobSeekerRegisterRequestDTO dto) {
        validateUniqueUsername(dto.getUsername());
        validateUniqueEmail(dto.getEmail());

        JobSeeker jobSeeker = new JobSeeker();
        jobSeeker.setName(dto.getName());
        jobSeeker.setUsername(dto.getUsername());
        jobSeeker.setEmail(dto.getEmail());
        jobSeeker.setPassword(passwordEncoder.encode(dto.getPassword()));
        jobSeeker.setDob(dto.getDob());
        jobSeeker.setRole(Role.JOB_SEEKER);
        jobSeekerRepository.save(jobSeeker);
    }

    public void registerEmployer(EmployerRegisterRequestDTO dto) {
        validateUniqueUsername(dto.getUsername());
        validateUniqueEmail(dto.getEmail());

        Employer employer = new Employer();
        employer.setName(dto.getName());
        employer.setUsername(dto.getUsername());
        employer.setEmail(dto.getEmail());
        employer.setPassword(passwordEncoder.encode(dto.getPassword()));
        employer.setCompanyName(dto.getCompanyName());
        employer.setIndustry(dto.getIndustry());
        employer.setRole(Role.EMPLOYER);
        employerRepository.save(employer);
    }

    public AuthResponseDTO signIn(SignInRequestDTO dto) {
        User user = userRepository.findByUsername(dto.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }

        String token = jwtUtil.generateToken(user.getUsername());

        return AuthResponseDTO.builder()
                .token(token)
                .role(user.getRole().name())
                .username(user.getUsername())
                .build();
    }

    private void validateUniqueUsername(String username) {
        if (userRepository.existsByUsername(username)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already in use");
        }
    }

    private void validateUniqueEmail(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already in use");
        }
    }
}
