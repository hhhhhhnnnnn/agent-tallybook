package com.agenttallybook.dto;

public record AuthResponse(
        Long userId,
        String username,
        String token
) {
}
