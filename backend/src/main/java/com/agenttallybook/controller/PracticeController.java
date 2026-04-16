package com.agenttallybook.controller;

import com.agenttallybook.common.ApiResponse;
import com.agenttallybook.dto.AnswerFeedbackResponse;
import com.agenttallybook.dto.CreateSessionRequest;
import com.agenttallybook.dto.GenerateQuestionRequest;
import com.agenttallybook.dto.QuestionResponse;
import com.agenttallybook.dto.SubmitAnswerRequest;
import com.agenttallybook.entity.PracticeRecord;
import com.agenttallybook.entity.PracticeSession;
import com.agenttallybook.service.PracticeService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/practice")
public class PracticeController {
    private final PracticeService practiceService;

    public PracticeController(PracticeService practiceService) {
        this.practiceService = practiceService;
    }

    @PostMapping("/sessions")
    public ApiResponse<PracticeSession> createSession(@Valid @RequestBody CreateSessionRequest request) {
        return ApiResponse.ok(practiceService.createSession(request));
    }

    @GetMapping("/sessions")
    public ApiResponse<List<PracticeSession>> listSessions() {
        return ApiResponse.ok(practiceService.listSessions());
    }

    @GetMapping("/sessions/{id}")
    public ApiResponse<Map<String, Object>> getSession(@PathVariable Long id) {
        return ApiResponse.ok(Map.of(
                "session", practiceService.getSession(id),
                "records", practiceService.listRecords(id)
        ));
    }

    @PostMapping("/questions")
    public ApiResponse<QuestionResponse> generateQuestion(@Valid @RequestBody GenerateQuestionRequest request) {
        return ApiResponse.ok(practiceService.generateQuestion(request));
    }

    @PostMapping("/answers")
    public ApiResponse<AnswerFeedbackResponse> submitAnswer(@Valid @RequestBody SubmitAnswerRequest request) {
        return ApiResponse.ok(practiceService.submitAnswer(request.recordId(), request.userAnswer()));
    }

    @PostMapping("/follow-up")
    public ApiResponse<PracticeRecord> followUp(@Valid @RequestBody SubmitAnswerRequest request) {
        return ApiResponse.ok(practiceService.requireRecord(request.recordId()));
    }

    @PostMapping("/sessions/{id}/finish")
    public ApiResponse<PracticeSession> finishSession(@PathVariable Long id) {
        return ApiResponse.ok(practiceService.finishSession(id));
    }
}
