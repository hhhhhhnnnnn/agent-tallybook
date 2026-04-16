package com.agenttallybook.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record NoteRequest(
        @NotBlank String title,
        @NotBlank String content,
        String summary,
        List<Long> tagIds
) {
}
