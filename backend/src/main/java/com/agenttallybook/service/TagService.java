package com.agenttallybook.service;

import com.agenttallybook.common.UserContext;
import com.agenttallybook.dto.TagRequest;
import com.agenttallybook.entity.Tag;
import com.agenttallybook.mapper.TagMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TagService {
    private final TagMapper tagMapper;

    public List<Tag> list() {
        return tagMapper.selectList(new LambdaQueryWrapper<Tag>()
                .eq(Tag::getUserId, UserContext.getUserId())
                .orderByAsc(Tag::getName));
    }

    public Tag create(TagRequest request) {
        Tag tag = new Tag();
        tag.setName(request.name().trim());
        tag.setColor(request.color() == null || request.color().isBlank() ? "#4f7cff" : request.color());
        tag.setUserId(UserContext.getUserId());
        tagMapper.insert(tag);
        return tag;
    }

    public Tag update(Long id, TagRequest request) {
        Tag tag = require(id);
        tag.setName(request.name().trim());
        tag.setColor(request.color() == null || request.color().isBlank() ? tag.getColor() : request.color());
        tagMapper.updateById(tag);
        return require(id);
    }

    public void delete(Long id) {
        require(id);
        tagMapper.deleteById(id);
    }

    public Tag require(Long id) {
        Tag tag = tagMapper.selectOne(new LambdaQueryWrapper<Tag>()
                .eq(Tag::getId, id)
                .eq(Tag::getUserId, UserContext.getUserId()));
        if (tag == null) {
            throw new IllegalArgumentException("标签不存在");
        }
        return tag;
    }
}
