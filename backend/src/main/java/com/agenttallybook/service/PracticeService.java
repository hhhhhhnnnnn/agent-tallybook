package com.agenttallybook.service;

import com.agenttallybook.common.UserContext;
import com.agenttallybook.domain.PracticeStatus;
import com.agenttallybook.dto.AnswerFeedbackResponse;
import com.agenttallybook.dto.CreateSessionRequest;
import com.agenttallybook.dto.GenerateQuestionRequest;
import com.agenttallybook.dto.QuestionResponse;
import com.agenttallybook.entity.Note;
import com.agenttallybook.entity.PracticeRecord;
import com.agenttallybook.entity.PracticeSession;
import com.agenttallybook.mapper.PracticeRecordMapper;
import com.agenttallybook.mapper.PracticeSessionMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.langchain4j.data.message.ChatMessage;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PracticeService {
    private final PracticeSessionMapper sessionMapper;
    private final PracticeRecordMapper recordMapper;
    private final NoteService noteService;
    private final LlmService llmService;
    private final JsonService jsonService;
    private final WeaknessService weaknessService;
    private final ChatMemoryService chatMemoryService;

    public List<PracticeSession> listSessions() {
        return sessionMapper.selectList(new LambdaQueryWrapper<PracticeSession>()
                .eq(PracticeSession::getUserId, UserContext.getUserId())
                .orderByDesc(PracticeSession::getCreatedAt));
    }

    public PracticeSession getSession(Long id) {
        PracticeSession session = sessionMapper.selectOne(new LambdaQueryWrapper<PracticeSession>()
                .eq(PracticeSession::getId, id)
                .eq(PracticeSession::getUserId, UserContext.getUserId()));
        if (session == null) {
            throw new IllegalArgumentException("练习会话不存在");
        }
        return session;
    }

    public List<PracticeRecord> listRecords(Long sessionId) {
        return recordMapper.selectList(new LambdaQueryWrapper<PracticeRecord>()
                .eq(PracticeRecord::getSessionId, sessionId)
                .orderByAsc(PracticeRecord::getCreatedAt));
    }

    public PracticeSession createSession(CreateSessionRequest request) {
        List<Note> notes = request.noteIds().stream().map(noteService::require).toList();
        PracticeSession session = new PracticeSession();
        session.setTitle(request.title() == null || request.title().isBlank()
                ? notes.get(0).getTitle() + " 等 " + notes.size() + " 篇笔记"
                : request.title().trim());
        session.setNoteIds(jsonService.write(request.noteIds()));
        session.setStatus(PracticeStatus.ACTIVE);
        session.setUserId(UserContext.getUserId());
        session.setStartedAt(LocalDateTime.now());
        sessionMapper.insert(session);
        return session;
    }

    @Transactional
    public QuestionResponse generateQuestion(GenerateQuestionRequest request) {
        getSession(request.sessionId());
        List<Note> notes = request.noteIds().stream().map(noteService::require).toList();
        PracticeRecord record = new PracticeRecord();
        record.setSessionId(request.sessionId());
        record.setQuestion("生成中");
        recordMapper.insert(record);
        QuestionResponse response = llmService.generateQuestion(record.getId(), notes);
        record.setQuestion(response.question());
        record.setExpectedPoints(jsonService.write(response.expectedPoints()));
        recordMapper.updateById(record);

        chatMemoryService.addAiMessage(request.sessionId(), response.question());
        return response;
    }

    @Transactional
    public AnswerFeedbackResponse submitAnswer(Long recordId, String userAnswer) {
        PracticeRecord record = requireRecord(recordId);
        PracticeSession session = getSession(record.getSessionId());
        List<Note> notes = jsonService.readLongList(session.getNoteIds()).stream().map(noteService::require).toList();

        List<ChatMessage> history = chatMemoryService.get(session.getId());
        AnswerFeedbackResponse response = llmService.evaluateWithHistory(recordId, notes, history, userAnswer);

        record.setUserAnswer(userAnswer);
        record.setScore(response.score());
        record.setMastery(response.mastery());
        record.setFeedback(response.feedback());
        record.setMissingPoints(jsonService.write(response.missingPoints()));
        record.setReferenceAnswer(response.referenceAnswer());
        record.setFollowUpQuestion(response.followUpQuestion());
        recordMapper.updateById(record);

        chatMemoryService.addUserMessage(session.getId(), userAnswer);
        chatMemoryService.addAiMessage(session.getId(), jsonService.write(feedbackMap(response)));

        List<Long> noteIds = jsonService.readLongList(session.getNoteIds());
        noteIds.forEach(noteId -> {
            noteService.updateMastery(noteId, response.score());
            weaknessService.record(noteId, recordId, response.missingPoints());
        });
        return response;
    }

    /**
     * 追问回答评价。
     * <p>
     * 加载会话历史后调用带上下文的评价接口，生成新的练习记录，
     * 并将本轮 Q&A 写入对话记忆，供后续评价使用。
     * </p>
     *
     * @param recordId  上一轮练习记录 ID
     * @param userAnswer 用户对追问的回答
     * @return AI 评价结果
     */
    @Transactional
    public AnswerFeedbackResponse followUp(Long recordId, String userAnswer) {
        PracticeRecord record = requireRecord(recordId);
        PracticeSession session = getSession(record.getSessionId());
        List<Note> notes = jsonService.readLongList(session.getNoteIds()).stream().map(noteService::require).toList();

        List<ChatMessage> history = chatMemoryService.get(session.getId());
        AnswerFeedbackResponse response = llmService.evaluateWithHistory(record.getId(), notes, history, userAnswer);

        PracticeRecord newRecord = new PracticeRecord();
        newRecord.setSessionId(session.getId());
        newRecord.setQuestion("追问");
        newRecord.setUserAnswer(userAnswer);
        newRecord.setScore(response.score());
        newRecord.setMastery(response.mastery());
        newRecord.setFeedback(response.feedback());
        newRecord.setMissingPoints(jsonService.write(response.missingPoints()));
        newRecord.setReferenceAnswer(response.referenceAnswer());
        newRecord.setFollowUpQuestion(response.followUpQuestion());
        recordMapper.insert(newRecord);

        chatMemoryService.addUserMessage(session.getId(), userAnswer);
        chatMemoryService.addAiMessage(session.getId(), jsonService.write(feedbackMap(response)));

        List<Long> noteIds = jsonService.readLongList(session.getNoteIds());
        noteIds.forEach(noteId -> {
            noteService.updateMastery(noteId, response.score());
            weaknessService.record(noteId, newRecord.getId(), response.missingPoints());
        });
        return response;
    }

    /** 将评价结果转为 Map，用于序列化后存入对话记忆 */
    private Map<String, Object> feedbackMap(AnswerFeedbackResponse response) {
        Map<String, Object> map = new HashMap<>();
        map.put("score", response.score());
        map.put("mastery", response.mastery().name());
        map.put("feedback", response.feedback());
        map.put("missingPoints", response.missingPoints());
        map.put("referenceAnswer", response.referenceAnswer());
        map.put("followUpQuestion", response.followUpQuestion());
        return map;
    }

    public PracticeRecord requireRecord(Long id) {
        PracticeRecord record = recordMapper.selectById(id);
        if (record == null) {
            throw new IllegalArgumentException("练习记录不存在");
        }
        return record;
    }

    public PracticeSession finishSession(Long sessionId) {
        PracticeSession session = getSession(sessionId);
        session.setStatus(PracticeStatus.FINISHED);
        session.setEndedAt(LocalDateTime.now());
        sessionMapper.updateById(session);
        return getSession(sessionId);
    }
}
