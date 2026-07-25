package com.agenttallybook.service;

import com.agenttallybook.domain.MasteryStatus;
import com.agenttallybook.dto.AnswerFeedbackResponse;
import com.agenttallybook.dto.QuestionResponse;
import com.agenttallybook.entity.LlmConfig;
import com.agenttallybook.entity.Note;
import com.agenttallybook.entity.Weakness;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.openai.OpenAiChatModel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LlmService {
    private final LlmConfigService configService;
    private final ObjectMapper objectMapper;

    private static final String COACH_ASSESSMENT_SYSTEM_PROMPT =
            "你是一个知识训练教练。请分析用户的训练数据并给出简洁的针对性建议。" +
            "请基于用户笔记掌握情况分布和待巩固的薄弱点，生成总体评估和重点方向。" +
            "语气友好、专业、有建设性。请返回严格JSON，不要返回Markdown。" +
            "JSON字段：overallAssessment（2-3句中文）, focusArea（1-2句中文）";

    private static final String COACH_QUESTION_SYSTEM_PROMPT =
            "你是一个知识复习教练。请只基于用户提供的笔记内容提出一个问题。" +
            "问题要测试用户是否真正理解关键概念，而不是只考察记忆原文。" +
            "不要询问笔记中没有的信息。" +
            "注意：用户在某些知识点上比较薄弱，题目应侧重这些薄弱点，以帮助巩固。" +
            "请返回严格JSON，不要返回Markdown。" +
            "JSON字段：question, expectedPoints, knowledgePoint, difficulty";

    public QuestionResponse generateQuestion(Long recordId, List<Note> notes) {
        List<ChatMessage> messages = List.of(
                new SystemMessage("你是一个知识复习教练。请只基于用户提供的笔记内容提出一个问题。问题要测试用户是否真正理解关键概念，而不是只考察记忆原文。不要询问笔记中没有的信息。请返回严格 JSON，不要返回 Markdown。JSON 字段：question, expectedPoints, knowledgePoint, difficulty。"),
                new UserMessage("笔记内容：\n" + joinNotes(notes))
        );
        JsonNode json = callJson(messages);
        return new QuestionResponse(
                recordId,
                text(json, "question", "请解释这组笔记中的一个核心概念。"),
                stringList(json, "expectedPoints"),
                text(json, "knowledgePoint", "综合知识点"),
                text(json, "difficulty", "MEDIUM")
        );
    }

    /**
     * 生成教练评估和建议。
     * <p>
     * 根据用户笔记掌握度分布和待巩固薄弱点数据，让 LLM 给出总体评估和重点方向。
     * </p>
     *
     * @param overviewData 聚合后的训练统计摘要（纯文本）
     * @return JSON 节点，包含 overallAssessment 和 focusArea 字段
     */
    public JsonNode generateCoachAssessment(String overviewData) {
        List<ChatMessage> messages = List.of(
                new SystemMessage(COACH_ASSESSMENT_SYSTEM_PROMPT),
                new UserMessage(overviewData)
        );
        return callJson(messages);
    }

    /**
     * 教练模式出题（带薄弱点上下文）。
     * <p>
     * 在标准出题 prompt 中注入用户薄弱点列表，让 AI 重点考察薄弱知识点。
     * </p>
     *
     * @param recordId  练习记录 ID
     * @param notes     训练关联的笔记列表
     * @param weaknesses 用户 OPEN 状态的薄弱点列表
     * @return 问题响应
     */
    public QuestionResponse generateCoachQuestion(Long recordId, List<Note> notes, List<Weakness> weaknesses) {
        String weaknessContext = weaknesses.isEmpty()
                ? ""
                : "该用户在以下知识点上比较薄弱，请重点考察这些方面：\n"
                        + weaknesses.stream()
                                .map(w -> "- " + w.getContent())
                                .distinct()
                                .collect(Collectors.joining("\n"));
        List<ChatMessage> messages = List.of(
                new SystemMessage(COACH_QUESTION_SYSTEM_PROMPT),
                new UserMessage(weaknessContext + "\n\n笔记内容：\n" + joinNotes(notes))
        );
        JsonNode json = callJson(messages);
        return new QuestionResponse(
                recordId,
                text(json, "question", "请解释这组笔记中的一个核心概念。"),
                stringList(json, "expectedPoints"),
                text(json, "knowledgePoint", "综合知识点"),
                text(json, "difficulty", "MEDIUM")
        );
    }

    public AnswerFeedbackResponse evaluateAnswer(Long recordId, List<Note> notes, String question, String userAnswer) {
        List<ChatMessage> messages = List.of(
                new SystemMessage("你是一个严格但友好的知识复习教练。请基于原始笔记、问题和用户答案进行评价。指出用户回答中正确的部分、遗漏的关键点和可改进表达。请给出 0-100 分评分，并判断掌握状态，mastery 只能是 WEAK、PARTIAL、MASTERED。请返回一个后续追问问题，用于进一步检查用户理解深度。请返回严格 JSON，不要返回 Markdown。JSON 字段：score, mastery, feedback, missingPoints, referenceAnswer, followUpQuestion。"),
                new UserMessage("原始笔记：\n%s\n\n问题：\n%s\n\n用户答案：\n%s".formatted(joinNotes(notes), question, userAnswer))
        );
        JsonNode json = callJson(messages);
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

    /**
     * 带对话历史的答案评价。
     * <p>
     * 将原始笔记、历史对话和用户最新回答组装为消息列表后调用大模型。
     * 适用于首次回答和追问评价，历史由调用方从 ChatMemoryService 获取并传入。
     * </p>
     *
     * @param recordId   练习记录 ID
     * @param notes      本次训练关联的笔记列表
     * @param history    历史对话消息，由 ChatMemoryService 加载
     * @param userContent 用户最新输入内容
     * @return AI 评价结果
     */
    public AnswerFeedbackResponse evaluateWithHistory(Long recordId, List<Note> notes,
                                                       List<ChatMessage> history, String userContent) {
        List<ChatMessage> messages = new ArrayList<>();
        messages.add(new SystemMessage("你是一个严格但友好的知识复习教练。请基于原始笔记和对话历史对用户的最新回答进行评价。指出用户回答中正确的部分、遗漏的关键点和可改进表达。请给出 0-100 分评分，并判断掌握状态，mastery 只能是 WEAK、PARTIAL、MASTERED。请返回一个后续追问问题，用于进一步检查用户理解深度。请返回严格 JSON，不要返回 Markdown。JSON 字段：score, mastery, feedback, missingPoints, referenceAnswer, followUpQuestion。"));
        messages.add(new UserMessage("原始笔记：\n" + joinNotes(notes)));
        messages.addAll(history);
        messages.add(new UserMessage(userContent));
        JsonNode json = callJson(messages);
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
        callJson(List.of(new UserMessage("请返回严格 JSON：{\"ok\":true}")));
        return true;
    }

    private JsonNode callJson(List<ChatMessage> messages) {
        LlmConfig config = configService.requireConfig();
        OpenAiChatModel model = OpenAiChatModel.builder()
                .baseUrl(config.getApiBaseUrl())
                .apiKey(config.getApiKey())
                .modelName(config.getModelName())
                .temperature(config.getTemperature().doubleValue())
                .logRequests(true)
                .logResponses(true)
                .build();
        ChatResponse response = model.chat(messages);
        try {
            return objectMapper.readTree(stripCodeFence(response.aiMessage().text()));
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
