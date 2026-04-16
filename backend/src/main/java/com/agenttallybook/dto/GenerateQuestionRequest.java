package com.agenttallybook.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record GenerateQuestionRequest(@NotNull Long sessionId, @NotEmpty List<Long> noteIds) {
}
