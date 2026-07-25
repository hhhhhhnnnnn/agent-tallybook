package com.agenttallybook.entity;

import com.agenttallybook.domain.WeaknessStatus;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("weakness")
public class Weakness {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long noteId;
    private Long practiceRecordId;
    private String content;
    private WeaknessStatus status;
    private Integer occurrenceCount;
    private Long userId;
    private LocalDateTime lastSeenAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
