package com.agenttallybook.controller;

import com.agenttallybook.common.ApiResponse;
import com.agenttallybook.dto.LlmConfigRequest;
import com.agenttallybook.dto.LlmConfigResponse;
import com.agenttallybook.service.LlmConfigService;
import com.agenttallybook.service.LlmService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/settings/llm")
public class SettingsController {
    private final LlmConfigService configService;
    private final LlmService llmService;

    public SettingsController(LlmConfigService configService, LlmService llmService) {
        this.configService = configService;
        this.llmService = llmService;
    }

    @GetMapping
    public ApiResponse<LlmConfigResponse> get() {
        return ApiResponse.ok(configService.get());
    }

    @PutMapping
    public ApiResponse<LlmConfigResponse> save(@Valid @RequestBody LlmConfigRequest request) {
        configService.save(request);
        return ApiResponse.ok(configService.get());
    }

    @PostMapping("/test")
    public ApiResponse<Map<String, Boolean>> test() {
        return ApiResponse.ok(Map.of("ok", llmService.testConnection()));
    }
}
