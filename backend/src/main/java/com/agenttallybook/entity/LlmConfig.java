package com.agenttallybook.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("llm_config")
public class LlmConfig {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String apiBaseUrl;
    private String apiKey;
    private String modelName;
    private BigDecimal temperature;
    private Long userId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
