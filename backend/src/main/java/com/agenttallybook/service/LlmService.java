package com.agenttallybook.service;

import com.agenttallybook.domain.MasteryStatus;
import com.agenttallybook.dto.AnswerFeedbackResponse;
import com.agenttallybook.dto.QuestionResponse;
import com.agenttallybook.entity.LlmConfig;
import com.agenttallybook.entity.Note;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class LlmService {
    private final LlmConfigService configService;
    private final ObjectMapper objectMapper;

    public LlmService(LlmConfigService configService, ObjectMapper objectMapper) {
        this.configService = configService;
        this.objectMapper = objectMapper;
    }

    public QuestionResponse generateQuestion(Long recordId, List<Note> notes) {
        String notesText = joinNotes(notes);
        String prompt = """
                你是一个知识复习教练。
                请只基于用户提供的笔记内容提出一个问题。
                问题要测试用户是否真正理解关键概念，而不是只考察记忆原文。
                不要询问笔记中没有的信息。
                请返回严格 JSON，不要返回 Markdown。
                JSON 字段：question, expectedPoints, knowledgePoint, difficulty。

                笔记内容：
                %s
                """.formatted(notesText);
        JsonNode json = callJson(prompt);
        return new QuestionResponse(
                recordId,
                text(json, "question", "请解释这组笔记中的一个核心概念。"),
                stringList(json, "expectedPoints"),
                text(json, "knowledgePoint", "综合知识点"),
                text(json, "difficulty", "MEDIUM")
        );
    }

    public AnswerFeedbackResponse evaluateAnswer(Long recordId, List<Note> notes, String question, String userAnswer) {
        String prompt = """
                你是一个严格但友好的知识复习教练。
                请基于原始笔记、问题和用户答案进行评价。
                指出用户回答中正确的部分、遗漏的关键点和可改进表达。
                请给出 0-100 分评分，并判断掌握状态，mastery 只能是 WEAK、PARTIAL、MASTERED。
                请返回一个后续追问问题，用于进一步检查用户理解深度。
                请返回严格 JSON，不要返回 Markdown。
                JSON 字段：score, mastery, feedback, missingPoints, referenceAnswer, followUpQuestion。

                原始笔记：
                %s

                问题：
                %s

                用户答案：
                %s
                """.formatted(joinNotes(notes), question, userAnswer);
        JsonNode json = callJson(prompt);
        int score = Math.max(0, Math.min(100, json.path("score").asInt(0)));
        MasteryStatus mastery = parseMastery(text(json, "mastery", score >= 85 ? "MASTERED" : score >= 60 ? "PARTIAL" : "WEAK"));
        return new AnswerFeedbackResponse(
                recordId,
                score,
                mastery,
                text(json, "feedback", "已完成评价。"),
                stringList(json, "missingPoints"),
                text(json, "referenceAnswer", ""),
                text(json, "followUpQuestion", "")
        );
    }

    public boolean testConnection() {
        callJson("请返回严格 JSON：{\"ok\":true}");
        return true;
    }

    private JsonNode callJson(String prompt) {
        LlmConfig config = configService.requireConfig();
        Map<String, Object> body = Map.of(
                "model", config.getModelName(),
                "temperature", config.getTemperature(),
                "messages", List.of(
                        Map.of("role", "system", "content", "你必须只输出合法 JSON。"),
                        Map.of("role", "user", "content", prompt)
                )
        );
        String response = RestClient.create(config.getApiBaseUrl())
                .post()
                .uri("/chat/completions")
                .contentType(MediaType.APPLICATION_JSON)
                .headers(headers -> headers.setBearerAuth(config.getApiKey()))
                .body(body)
                .retrieve()
                .body(String.class);
        try {
            String content = objectMapper.readTree(response).path("choices").path(0).path("message").path("content").asText();
            return objectMapper.readTree(stripCodeFence(content));
        } catch (Exception exception) {
            throw new IllegalArgumentException("模型返回无法解析为 JSON");
        }
    }

    private String joinNotes(List<Note> notes) {
        StringBuilder builder = new StringBuilder();
        for (Note note : notes) {
            builder.append("## ").append(note.getTitle()).append("\n").append(note.getContent()).append("\n\n");
        }
        return builder.toString();
    }

    private String stripCodeFence(String content) {
        String trimmed = content.trim();
        if (trimmed.startsWith("```")) {
            trimmed = trimmed.replaceFirst("^```json\\s*", "").replaceFirst("^```\\s*", "");
            trimmed = trimmed.replaceFirst("\\s*```$", "");
        }
        return trimmed.trim();
    }

    private String text(JsonNode node, String field, String fallback) {
        String value = node.path(field).asText();
        return value == null || value.isBlank() ? fallback : value;
    }

    private List<String> stringList(JsonNode node, String field) {
        List<String> values = new ArrayList<>();
        JsonNode array = node.path(field);
        if (array.isArray()) {
            array.forEach(item -> values.add(item.asText()));
        }
        return values;
    }

    private MasteryStatus parseMastery(String value) {
        try {
            return MasteryStatus.valueOf(value);
        } catch (Exception exception) {
            return MasteryStatus.PARTIAL;
        }
    }
}
