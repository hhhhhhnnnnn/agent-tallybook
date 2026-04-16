package com.agenttallybook.service;

import com.agenttallybook.dto.TagRequest;
import com.agenttallybook.entity.Tag;
import com.agenttallybook.mapper.TagMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TagService {
    private final TagMapper tagMapper;

    public TagService(TagMapper tagMapper) {
        this.tagMapper = tagMapper;
    }

    public List<Tag> list() {
        return tagMapper.selectList(new LambdaQueryWrapper<Tag>().orderByAsc(Tag::getName));
    }

    public Tag create(TagRequest request) {
        Tag tag = new Tag();
        tag.setName(request.name().trim());
        tag.setColor(request.color() == null || request.color().isBlank() ? "#4f7cff" : request.color());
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
        tagMapper.deleteById(id);
    }

    public Tag require(Long id) {
        Tag tag = tagMapper.selectById(id);
        if (tag == null) {
            throw new IllegalArgumentException("标签不存在");
        }
        return tag;
    }
}
