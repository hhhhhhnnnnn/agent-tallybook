package com.agenttallybook.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record LlmConfigRequest(
        @NotBlank String apiBaseUrl,
        @NotBlank String apiKey,
        @NotBlank String modelName,
        @NotNull BigDecimal temperature
) {
}
