package com.agenttallybook.service;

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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PracticeService {
    private final PracticeSessionMapper sessionMapper;
    private final PracticeRecordMapper recordMapper;
    private final NoteService noteService;
    private final LlmService llmService;
    private final JsonService jsonService;
    private final WeaknessService weaknessService;

    public PracticeService(
            PracticeSessionMapper sessionMapper,
            PracticeRecordMapper recordMapper,
            NoteService noteService,
            LlmService llmService,
            JsonService jsonService,
            WeaknessService weaknessService
    ) {
        this.sessionMapper = sessionMapper;
        this.recordMapper = recordMapper;
        this.noteService = noteService;
        this.llmService = llmService;
        this.jsonService = jsonService;
        this.weaknessService = weaknessService;
    }

    public List<PracticeSession> listSessions() {
        return sessionMapper.selectList(new LambdaQueryWrapper<PracticeSession>().orderByDesc(PracticeSession::getCreatedAt));
    }

    public PracticeSession getSession(Long id) {
        PracticeSession session = sessionMapper.selectById(id);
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
        return response;
    }

    @Transactional
    public AnswerFeedbackResponse submitAnswer(Long recordId, String userAnswer) {
        PracticeRecord record = requireRecord(recordId);
        PracticeSession session = getSession(record.getSessionId());
        List<Note> notes = jsonService.readLongList(session.getNoteIds()).stream().map(noteService::require).toList();
        AnswerFeedbackResponse response = llmService.evaluateAnswer(recordId, notes, record.getQuestion(), userAnswer);

        record.setUserAnswer(userAnswer);
        record.setScore(response.score());
        record.setMastery(response.mastery());
        record.setFeedback(response.feedback());
        record.setMissingPoints(jsonService.write(response.missingPoints()));
        record.setReferenceAnswer(response.referenceAnswer());
        record.setFollowUpQuestion(response.followUpQuestion());
        recordMapper.updateById(record);

        List<Long> noteIds = jsonService.readLongList(session.getNoteIds());
        noteIds.forEach(noteId -> {
            noteService.updateMastery(noteId, response.score());
            weaknessService.record(noteId, recordId, response.missingPoints());
        });
        return response;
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
