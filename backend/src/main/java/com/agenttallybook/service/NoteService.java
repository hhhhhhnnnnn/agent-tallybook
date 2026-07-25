package com.agenttallybook.service;

import com.agenttallybook.common.UserContext;
import com.agenttallybook.domain.MasteryStatus;
import com.agenttallybook.dto.NoteRequest;
import com.agenttallybook.dto.NoteResponse;
import com.agenttallybook.entity.Note;
import com.agenttallybook.entity.NoteTag;
import com.agenttallybook.entity.Tag;
import com.agenttallybook.mapper.NoteMapper;
import com.agenttallybook.mapper.NoteTagMapper;
import com.agenttallybook.mapper.TagMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class NoteService {
    private final NoteMapper noteMapper;
    private final NoteTagMapper noteTagMapper;
    private final TagMapper tagMapper;

    public List<NoteResponse> list(String keyword, Long tagId) {
        Long userId = UserContext.getUserId();
        Set<Long> limitedIds = null;
        if (tagId != null) {
            limitedIds = new HashSet<>(noteTagMapper.selectList(new LambdaQueryWrapper<NoteTag>()
                            .eq(NoteTag::getTagId, tagId))
                    .stream().map(NoteTag::getNoteId).toList());
            if (limitedIds.isEmpty()) {
                return List.of();
            }
        }

        LambdaQueryWrapper<Note> wrapper = new LambdaQueryWrapper<Note>()
                .eq(Note::getUserId, userId)
                .orderByDesc(Note::getUpdatedAt);
        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(query -> query.like(Note::getTitle, keyword).or().like(Note::getContent, keyword));
        }
        if (limitedIds != null) {
            wrapper.in(Note::getId, limitedIds);
        }
        return noteMapper.selectList(wrapper).stream().map(this::toResponse).toList();
    }

    public NoteResponse get(Long id) {
        return toResponse(require(id));
    }

    @Transactional
    public NoteResponse create(NoteRequest request) {
        Note note = new Note();
        note.setTitle(request.title().trim());
        note.setContent(request.content());
        note.setSummary(request.summary());
        note.setMasteryStatus(MasteryStatus.UNPRACTICED);
        note.setAverageScore(BigDecimal.ZERO);
        note.setPracticeCount(0);
        note.setUserId(UserContext.getUserId());
        noteMapper.insert(note);
        replaceTags(note.getId(), request.tagIds());
        return get(note.getId());
    }

    @Transactional
    public NoteResponse update(Long id, NoteRequest request) {
        Note note = require(id);
        note.setTitle(request.title().trim());
        note.setContent(request.content());
        note.setSummary(request.summary());
        noteMapper.updateById(note);
        replaceTags(id, request.tagIds());
        return get(id);
    }

    @Transactional
    public void delete(Long id) {
        require(id);
        noteTagMapper.delete(new LambdaQueryWrapper<NoteTag>().eq(NoteTag::getNoteId, id));
        noteMapper.deleteById(id);
    }

    @Transactional
    public void updateMastery(Long noteId, int score) {
        Note note = require(noteId);
        int currentCount = note.getPracticeCount() == null ? 0 : note.getPracticeCount();
        BigDecimal currentAverage = note.getAverageScore() == null ? BigDecimal.ZERO : note.getAverageScore();
        BigDecimal nextAverage = currentAverage.multiply(BigDecimal.valueOf(currentCount))
                .add(BigDecimal.valueOf(score))
                .divide(BigDecimal.valueOf(currentCount + 1), 2, RoundingMode.HALF_UP);
        note.setPracticeCount(currentCount + 1);
        note.setAverageScore(nextAverage);
        note.setMasteryStatus(resolveMastery(nextAverage.intValue()));
        noteMapper.updateById(note);
    }

    public Note require(Long id) {
        Note note = noteMapper.selectOne(new LambdaQueryWrapper<Note>()
                .eq(Note::getId, id)
                .eq(Note::getUserId, UserContext.getUserId()));
        if (note == null) {
            throw new IllegalArgumentException("笔记不存在");
        }
        return note;
    }

    private void replaceTags(Long noteId, List<Long> tagIds) {
        noteTagMapper.delete(new LambdaQueryWrapper<NoteTag>().eq(NoteTag::getNoteId, noteId));
        if (tagIds == null || tagIds.isEmpty()) {
            return;
        }
        tagIds.stream().distinct().forEach(tagId -> {
            NoteTag noteTag = new NoteTag();
            noteTag.setNoteId(noteId);
            noteTag.setTagId(tagId);
            noteTagMapper.insert(noteTag);
        });
    }

    private NoteResponse toResponse(Note note) {
        List<Long> tagIds = noteTagMapper.selectList(new LambdaQueryWrapper<NoteTag>()
                        .eq(NoteTag::getNoteId, note.getId()))
                .stream().map(NoteTag::getTagId).toList();
        List<Tag> tags = tagIds.isEmpty()
                ? List.of()
                : tagMapper.selectList(new LambdaQueryWrapper<Tag>().in(Tag::getId, tagIds));
        return new NoteResponse(
                note.getId(),
                note.getTitle(),
                note.getContent(),
                note.getSummary(),
                note.getMasteryStatus(),
                note.getAverageScore(),
                note.getPracticeCount(),
                tags,
                note.getCreatedAt(),
                note.getUpdatedAt()
        );
    }

    private MasteryStatus resolveMastery(int score) {
        if (score >= 85) {
            return MasteryStatus.MASTERED;
        }
        if (score >= 60) {
            return MasteryStatus.PARTIAL;
        }
        return MasteryStatus.WEAK;
    }
}
