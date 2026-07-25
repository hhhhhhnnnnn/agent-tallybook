package com.agenttallybook.controller;

import com.agenttallybook.common.ApiResponse;
import com.agenttallybook.dto.CoachOverviewResponse;
import com.agenttallybook.dto.GenerateQuestionRequest;
import com.agenttallybook.dto.QuestionResponse;
import com.agenttallybook.service.CoachService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/coach")
public class CoachController {

    private final CoachService coachService;

    public CoachController(CoachService coachService) {
        this.coachService = coachService;
    }

    @GetMapping("/overview")
    public ApiResponse<CoachOverviewResponse> overview() {
        return ApiResponse.ok(coachService.getOverview());
    }

    @PostMapping("/questions")
    public ApiResponse<QuestionResponse> generateQuestion(@Valid @RequestBody GenerateQuestionRequest request) {
        return ApiResponse.ok(coachService.generateCoachQuestion(request));
    }
}
