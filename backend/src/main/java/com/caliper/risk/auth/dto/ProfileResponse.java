package com.caliper.risk.auth.dto;

public record ProfileResponse(
        String email,
        String role,
        boolean active
) {}
