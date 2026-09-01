package com.caliper.risk.auth.dto;

import java.time.Instant;

public record LoginResponse(
        String accessToken,
        Instant expiresAt,
        String email,
        String role
) {
}