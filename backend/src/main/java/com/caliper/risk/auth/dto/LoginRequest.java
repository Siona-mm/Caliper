package com.caliper.risk.auth.dto;

public record LoginRequest(
        String email,
        String password
) {
}