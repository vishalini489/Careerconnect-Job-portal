package com.job.controller;

import com.job.dto.EmployerRegisterRequestDTO;
import com.job.dto.JobSeekerRegisterRequestDTO;
import com.job.dto.SignInRequestDTO;
import com.job.dto.AuthResponseDTO;
import com.job.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/signup/jobseeker")
    public ResponseEntity<Void> registerJobSeeker(@Valid @RequestBody JobSeekerRegisterRequestDTO dto) {
        authService.registerJobSeeker(dto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/signup/employer")
    public ResponseEntity<Void> registerEmployer(@Valid @RequestBody EmployerRegisterRequestDTO dto) {
        authService.registerEmployer(dto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/signin")
    public ResponseEntity<AuthResponseDTO> signIn(@Valid @RequestBody SignInRequestDTO dto) {
        return ResponseEntity.ok(authService.signIn(dto));
    }

    /* Password Recovery Endpoints */
    private final com.job.service.UserService userService;

    @PostMapping("/forgot-password")
    public ResponseEntity<Void> forgotPassword(@RequestParam String email) {
        userService.forgotPassword(email);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(@RequestParam String token, @RequestParam String newPassword) {
        userService.resetPassword(token, newPassword);
        return ResponseEntity.ok().build();
    }
}
