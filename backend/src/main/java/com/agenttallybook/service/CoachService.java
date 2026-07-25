package com.agenttallybook.service;

import com.agenttallybook.common.UserContext;
import com.agenttallybook.domain.MasteryStatus;
import com.agenttallybook.domain.WeaknessStatus;
import com.agenttallybook.dto.CoachOverviewResponse;
import com.agenttallybook.dto.GenerateQuestionRequest;
import com.agenttallybook.dto.QuestionResponse;
import com.agenttallybook.dto.WeakNoteSummary;
import com.agenttallybook.entity.Note;
import com.agenttallybook.entity.PracticeRecord;
import com.agenttallybook.entity.Weakness;
import com.agenttallybook.mapper.NoteMapper;
import com.agenttallybook.mapper.PracticeRecordMapper;
import com.agenttallybook.mapper.WeaknessMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CoachService {

    private final NoteService noteService;
    private final WeaknessService weaknessService;
    private final LlmService llmService;
    private final NoteMapper noteMapper;
    private final WeaknessMapper weaknessMapper;
    private final PracticeRecordMapper practiceRecordMapper;
    private final ChatMemoryService chatMemoryService;
    private final JsonService jsonService;

    /**
     * 获取教练面板总览数据。
     * <p>
     * 聚合用户所有笔记的掌握度分布和 OPEN 薄弱点，将统计摘要传给 LLM，
     * 生成个性化评估和建议。
     * </p>
     */
    public CoachOverviewResponse getOverview() {
        Long userId = UserContext.getUserId();

        // 1. 获取用户所有笔记
        List<Note> allNotes = noteMapper.selectList(
                new LambdaQueryWrapper<Note>().eq(Note::getUserId, userId));

        // 2. 计算掌握度分布
        Map<MasteryStatus, Integer> distribution = new HashMap<>();
        for (MasteryStatus s : MasteryStatus.values()) {
            distribution.put(s, 0);
        }
        for (Note n : allNotes) {
            distribution.merge(n.getMasteryStatus(), 1, Integer::sum);
        }

        // 3. 获取所有 OPEN 薄弱点
        List<Weakness> openWeaknesses = weaknessService.list(WeaknessStatus.OPEN);

        // 4. 按 noteId 分组
        Map<Long, List<Weakness>> weaknessesByNote = openWeaknesses.stream()
                .collect(Collectors.groupingBy(Weakness::getNoteId));

        // 5. 构建 WeakNoteSummary，按薄弱点数量降序、平均分升序排列，取 top 5
        Map<Long, Note> noteMap = allNotes.stream()
                .collect(Collectors.toMap(Note::getId, n -> n));
        List<WeakNoteSummary> weakNotes = weaknessesByNote.entrySet().stream()
                .map(entry -> {
                    Note note = noteMap.get(entry.getKey());
                    List<Weakness> wl = entry.getValue();
                    return new WeakNoteSummary(
                            entry.getKey(),
                            note != null ? note.getTitle() : "未知笔记",
                            note != null ? note.getAverageScore() : BigDecimal.ZERO,
                            note != null ? note.getMasteryStatus() : MasteryStatus.UNPRACTICED,
                            wl.size(),
                            wl.stream().map(Weakness::getContent).toList()
                    );
                })
                .sorted(Comparator
                        .<WeakNoteSummary, Integer>comparing(w -> -w.weaknessCount())
                        .thenComparing(w -> w.averageScore()))
                .limit(5)
                .toList();

        // 6. 构建 LLM 输入摘要
        String assessmentData = buildAssessmentPrompt(allNotes, distribution, weakNotes, openWeaknesses);

        // 7. 调用 LLM
        JsonNode llmResult = llmService.generateCoachAssessment(assessmentData);

        return new CoachOverviewResponse(
                text(llmResult, "overallAssessment", "继续保持练习节奏，重点关注尚未掌握的笔记。"),
                text(llmResult, "focusArea", "建议优先复习薄弱点较多的笔记。"),
                weakNotes,
                weakNotes.stream().map(WeakNoteSummary::noteId).toList(),
                distribution,
                allNotes.size(),
                openWeaknesses.size()
        );
    }

    /**
     * 教练模式出题。
     * <p>
     * 创建练习记录后调用 LLM 出题，prompt 中注入薄弱点上下文使问题更有针对性。
     * </p>
     *
     * @param request 出题请求（sessionId + noteIds）
     * @return AI 生成的问题
     */
    @Transactional
    public QuestionResponse generateCoachQuestion(GenerateQuestionRequest request) {
        List<Note> notes = request.noteIds().stream().map(noteService::require).toList();

        // 获取选中笔记相关的 OPEN 薄弱点
        List<Weakness> relevantWeaknesses = weaknessMapper.selectList(
                new LambdaQueryWrapper<Weakness>()
                        .eq(Weakness::getUserId, UserContext.getUserId())
                        .eq(Weakness::getStatus, WeaknessStatus.OPEN)
                        .in(Weakness::getNoteId, request.noteIds()));

        // 创建练习记录
        PracticeRecord record = new PracticeRecord();
        record.setSessionId(request.sessionId());
        record.setQuestion("生成中");
        practiceRecordMapper.insert(record);

        // LLM 出题（带薄弱点上下文）
        QuestionResponse response = llmService.generateCoachQuestion(record.getId(), notes, relevantWeaknesses);

        // 更新练习记录
        record.setQuestion(response.question());
        record.setExpectedPoints(jsonService.write(response.expectedPoints()));
        practiceRecordMapper.updateById(record);

        chatMemoryService.addAiMessage(request.sessionId(), response.question());
        return response;
    }

    /**
     * 构建传给 LLM 的训练数据摘要。
     */
    private String buildAssessmentPrompt(List<Note> allNotes, Map<MasteryStatus, Integer> distribution,
                                          List<WeakNoteSummary> weakNotes, List<Weakness> openWeaknesses) {
        StringBuilder sb = new StringBuilder();
        sb.append("用户笔记统计：\n");
        sb.append("- 总笔记数：").append(allNotes.size()).append("\n");
        sb.append("- 掌握分布：");
        for (MasteryStatus s : MasteryStatus.values()) {
            sb.append(s.name()).append(" ").append(distribution.get(s)).append("个，");
        }
        sb.setLength(sb.length() - 1);
        sb.append("\n\n");

        if (!weakNotes.isEmpty()) {
            sb.append("薄弱笔记（分数最低、薄弱点最多的笔记）：\n");
            for (WeakNoteSummary wns : weakNotes) {
                sb.append(String.format("%d. \"%s\"（平均分：%s，薄弱点：%d个）\n",
                        weakNotes.indexOf(wns) + 1, wns.noteTitle(), wns.averageScore(), wns.weaknessCount()));
                for (String w : wns.weaknesses()) {
                    sb.append("   - ").append(w).append("\n");
                }
            }
            sb.append("\n");
        }

        if (!openWeaknesses.isEmpty()) {
            sb.append("所有待巩固薄弱点（按笔记分组）：\n");
            Map<Long, List<Weakness>> grouped = openWeaknesses.stream()
                    .collect(Collectors.groupingBy(Weakness::getNoteId));
            grouped.forEach((noteId, weaknesses) -> {
                String title = allNotes.stream()
                        .filter(n -> n.getId().equals(noteId))
                        .map(Note::getTitle)
                        .findFirst().orElse("未知笔记");
                sb.append(title).append("：\n");
                for (Weakness w : weaknesses) {
                    sb.append("  - ").append(w.getContent());
                    if (w.getOccurrenceCount() > 1) {
                        sb.append("（出现").append(w.getOccurrenceCount()).append("次）");
                    }
                    sb.append("\n");
                }
            });
        }

        return sb.toString();
    }

    private String text(JsonNode node, String field, String fallback) {
        String value = node.path(field).asText();
        return value == null || value.isBlank() ? fallback : value;
    }
}
