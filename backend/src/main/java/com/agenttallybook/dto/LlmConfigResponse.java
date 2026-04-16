package com.agenttallybook.dto;

import java.math.BigDecimal;

public record LlmConfigResponse(Long id, String apiBaseUrl, String maskedApiKey, String modelName, BigDecimal temperature) {
}
