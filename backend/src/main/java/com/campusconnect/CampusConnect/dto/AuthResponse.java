package com.campusconnect.CampusConnect.dto;

import java.time.Instant;

public record AuthResponse(String accessToken, String tokenType, Instant expiresAt, UserView user) {
    public record UserView(Long id, String fullName, String email, String role) {}
}
