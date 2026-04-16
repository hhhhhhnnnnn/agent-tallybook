package com.agenttallybook.controller;

import com.agenttallybook.common.ApiResponse;
import com.agenttallybook.domain.WeaknessStatus;
import com.agenttallybook.dto.WeaknessStatusRequest;
import com.agenttallybook.entity.Weakness;
import com.agenttallybook.service.WeaknessService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/weaknesses")
public class WeaknessController {
    private final WeaknessService weaknessService;

    public WeaknessController(WeaknessService weaknessService) {
        this.weaknessService = weaknessService;
    }

    @GetMapping
    public ApiResponse<List<Weakness>> list(@RequestParam(required = false) WeaknessStatus status) {
        return ApiResponse.ok(weaknessService.list(status));
    }

    @GetMapping("/{id}")
    public ApiResponse<Weakness> get(@PathVariable Long id) {
        return ApiResponse.ok(weaknessService.get(id));
    }

    @PutMapping("/{id}/status")
    public ApiResponse<Weakness> updateStatus(@PathVariable Long id, @Valid @RequestBody WeaknessStatusRequest request) {
        return ApiResponse.ok(weaknessService.updateStatus(id, request.status()));
    }
}
