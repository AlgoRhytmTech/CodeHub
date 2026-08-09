package com.AlgoRhythmTech.codehub.auth.dto;

import java.time.Instant;

public record UserResponse(
        Long id,
        String username,
        String email,
        String displayName,
        String role,
        Instant createdAt,
        Instant updatedAt,
        boolean enabled
) {
}