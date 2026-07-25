package com.agenttallybook.dto;

import com.agenttallybook.domain.MasteryStatus;
import java.math.BigDecimal;
import java.util.List;

public record WeakNoteSummary(
        Long noteId,
        String noteTitle,
        BigDecimal averageScore,
        MasteryStatus masteryStatus,
        int weaknessCount,
        List<String> weaknesses
) {
}
