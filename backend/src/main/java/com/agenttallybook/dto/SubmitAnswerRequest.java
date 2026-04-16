package com.agenttallybook.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SubmitAnswerRequest(@NotNull Long recordId, @NotBlank String userAnswer) {
}
