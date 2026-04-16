package com.agenttallybook.dto;

import com.agenttallybook.domain.MasteryStatus;

import java.util.List;

public record AnswerFeedbackResponse(
        Long recordId,
        Integer score,
        MasteryStatus mastery,
        String feedback,
        List<String> missingPoints,
        String referenceAnswer,
        String followUpQuestion
) {
}
