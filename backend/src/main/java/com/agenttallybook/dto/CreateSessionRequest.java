package com.agenttallybook.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record CreateSessionRequest(String title, @NotEmpty List<Long> noteIds) {
}
