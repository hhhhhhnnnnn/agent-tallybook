package com.agenttallybook.dto;

import java.util.List;

public record QuestionResponse(
        Long recordId,
        String question,
        List<String> expectedPoints,
        String knowledgePoint,
        String difficulty
) {
}
