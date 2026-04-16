package com.agenttallybook.dto;

import com.agenttallybook.domain.MasteryStatus;
import com.agenttallybook.entity.Tag;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record NoteResponse(
        Long id,
        String title,
        String content,
        String summary,
        MasteryStatus masteryStatus,
        BigDecimal averageScore,
        Integer practiceCount,
        List<Tag> tags,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
