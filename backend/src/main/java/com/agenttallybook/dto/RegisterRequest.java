package com.agenttallybook.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Size(min = 2, max = 64) String username,
        @NotBlank @Size(min = 6, max = 64) String password
) {
}
