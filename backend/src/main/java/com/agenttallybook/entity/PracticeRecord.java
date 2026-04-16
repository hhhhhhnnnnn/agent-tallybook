package com.agenttallybook.entity;

import com.agenttallybook.domain.MasteryStatus;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("practice_record")
public class PracticeRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long sessionId;
    private String question;
    private String expectedPoints;
    private String userAnswer;
    private Integer score;
    private MasteryStatus mastery;
    private String feedback;
    private String missingPoints;
    private String referenceAnswer;
    private String followUpQuestion;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
