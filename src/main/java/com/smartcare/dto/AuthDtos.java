package com.smartcare.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class AuthDtos {

    public record RegisterRequest(
            @NotBlank String username,
            @NotBlank @Pattern(regexp = "^1\\d{10}$", message = "手机号格式不正确") String phone,
            @NotBlank String password
    ) {
    }

    public record LoginRequest(
            @NotBlank String phone,
            @NotBlank String password
    ) {
    }

    public record TokenResponse(String token, String role, Long uid, String username) {
    }

    private AuthDtos() {
    }
}
