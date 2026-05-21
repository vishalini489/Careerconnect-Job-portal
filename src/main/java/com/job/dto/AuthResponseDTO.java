package com.job.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class AuthResponseDTO {
    String token;
    String role;
    String username;
}
