package com.job.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmployerRegisterRequestDTO {

    @NotBlank(message = "Contact name is required")
    private String name;

    @NotBlank(message = "Username is required")
    private String username;

    @NotBlank(message = "Password is required")
    private String password;

    @NotBlank(message = "Company name is required")
    private String companyName;

    @Email
    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank(message = "Industry is required")
    private String industry;
}
