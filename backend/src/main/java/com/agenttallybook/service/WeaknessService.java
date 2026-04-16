package com.agenttallybook.service;

import com.agenttallybook.domain.WeaknessStatus;
import com.agenttallybook.entity.Weakness;
import com.agenttallybook.mapper.WeaknessMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class WeaknessService {
    private final WeaknessMapper weaknessMapper;

    public WeaknessService(WeaknessMapper weaknessMapper) {
        this.weaknessMapper = weaknessMapper;
    }

    public List<Weakness> list(WeaknessStatus status) {
        LambdaQueryWrapper<Weakness> wrapper = new LambdaQueryWrapper<Weakness>().orderByDesc(Weakness::getLastSeenAt);
        if (status != null) {
            wrapper.eq(Weakness::getStatus, status);
        }
        return weaknessMapper.selectList(wrapper);
    }

    public Weakness get(Long id) {
        Weakness weakness = weaknessMapper.selectById(id);
        if (weakness == null) {
            throw new IllegalArgumentException("薄弱点不存在");
        }
        return weakness;
    }

    public void record(Long noteId, Long practiceRecordId, List<String> missingPoints) {
        if (missingPoints == null || missingPoints.isEmpty()) {
            return;
        }
        for (String point : missingPoints) {
            if (point == null || point.isBlank()) {
                continue;
            }
            Weakness existing = weaknessMapper.selectOne(new LambdaQueryWrapper<Weakness>()
                    .eq(Weakness::getNoteId, noteId)
                    .eq(Weakness::getContent, point)
                    .last("LIMIT 1"));
            if (existing == null) {
                Weakness weakness = new Weakness();
                weakness.setNoteId(noteId);
                weakness.setPracticeRecordId(practiceRecordId);
                weakness.setContent(point);
                weakness.setStatus(WeaknessStatus.OPEN);
                weakness.setOccurrenceCount(1);
                weakness.setLastSeenAt(LocalDateTime.now());
                weaknessMapper.insert(weakness);
            } else {
                existing.setPracticeRecordId(practiceRecordId);
                existing.setOccurrenceCount(existing.getOccurrenceCount() + 1);
                existing.setLastSeenAt(LocalDateTime.now());
                existing.setStatus(WeaknessStatus.OPEN);
                weaknessMapper.updateById(existing);
            }
        }
    }

    public Weakness updateStatus(Long id, WeaknessStatus status) {
        Weakness weakness = get(id);
        weakness.setStatus(status);
        weaknessMapper.updateById(weakness);
        return get(id);
    }
}
