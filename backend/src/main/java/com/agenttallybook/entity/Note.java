package com.agenttallybook.entity;

import com.agenttallybook.domain.MasteryStatus;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("note")
public class Note {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String content;
    private String summary;
    private MasteryStatus masteryStatus;
    private BigDecimal averageScore;
    private Integer practiceCount;
    private Long userId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
