package com.agenttallybook.service;

import com.agenttallybook.common.UserContext;
import com.agenttallybook.dto.LlmConfigRequest;
import com.agenttallybook.dto.LlmConfigResponse;
import com.agenttallybook.entity.LlmConfig;
import com.agenttallybook.mapper.LlmConfigMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LlmConfigService {
    private final LlmConfigMapper llmConfigMapper;

    public LlmConfigResponse get() {
        LlmConfig config = currentOrNull();
        return config == null ? null : toResponse(config);
    }

    public LlmConfig save(LlmConfigRequest request) {
        LlmConfig config = currentOrNull();
        if (config == null) {
            config = new LlmConfig();
        }
        config.setApiBaseUrl(trimTrailingSlash(request.apiBaseUrl()));
        config.setApiKey(request.apiKey());
        config.setModelName(request.modelName());
        config.setTemperature(request.temperature());
        if (config.getId() == null) {
            config.setUserId(UserContext.getUserId());
            llmConfigMapper.insert(config);
        } else {
            llmConfigMapper.updateById(config);
        }
        return config;
    }

    public LlmConfig requireConfig() {
        LlmConfig config = currentOrNull();
        if (config == null) {
            throw new IllegalArgumentException("请先在设置页配置大模型接口");
        }
        return config;
    }

    private LlmConfig currentOrNull() {
        return llmConfigMapper.selectOne(new LambdaQueryWrapper<LlmConfig>()
                .eq(LlmConfig::getUserId, UserContext.getUserId()));
    }

    private LlmConfigResponse toResponse(LlmConfig config) {
        String key = config.getApiKey();
        String masked = key == null || key.length() <= 8 ? "********" : key.substring(0, 4) + "****" + key.substring(key.length() - 4);
        return new LlmConfigResponse(config.getId(), config.getApiBaseUrl(), masked, config.getModelName(), config.getTemperature());
    }

    private String trimTrailingSlash(String value) {
        String result = value.trim();
        while (result.endsWith("/")) {
            result = result.substring(0, result.length() - 1);
        }
        return result;
    }
}
