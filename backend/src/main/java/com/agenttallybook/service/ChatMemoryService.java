package com.agenttallybook.service;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageDeserializer;
import dev.langchain4j.data.message.ChatMessageSerializer;
import dev.langchain4j.data.message.UserMessage;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Redis 对话记忆服务。
 * <p>
 * 基于 LangChain4j 的消息序列化能力，将每个练习会话的对话历史持久化到 Redis。
 * 自动维护 20 条消息的滑动窗口，并对过期会话（7 天）自动淘汰。
 * </p>
 */
@Service
public class ChatMemoryService {

    /** Redis key 前缀 */
    private static final String KEY_PREFIX = "practice:chat:";
    /** 单会话最大消息数（约 10 轮 Q&A） */
    private static final int MAX_MESSAGES = 20;
    /** 会话记忆 TTL */
    private static final Duration TTL = Duration.ofDays(7);

    private final StringRedisTemplate redisTemplate;

    public ChatMemoryService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * 存储一条用户消息到会话记忆。
     *
     * @param sessionId 练习会话 ID
     * @param text      用户消息内容
     */
    public void addUserMessage(Long sessionId, String text) {
        add(sessionId, new UserMessage(text));
    }

    /**
     * 存储一条 AI 消息到会话记忆。
     * <p>
     * 用于保存 AI 生成的问题、评价反馈等，为后续带上下文的评价提供历史依据。
     * </p>
     *
     * @param sessionId 练习会话 ID
     * @param text      AI 消息内容
     */
    public void addAiMessage(Long sessionId, String text) {
        add(sessionId, new AiMessage(text));
    }

    /**
     * 存储任意类型消息到会话记忆。
     * <p>
     * 超出窗口上限时自动丢弃最旧消息。
     * </p>
     *
     * @param sessionId 练习会话 ID
     * @param message   LangChain4j 消息对象
     */
    public void add(Long sessionId, ChatMessage message) {
        List<ChatMessage> messages = get(sessionId);
        messages.add(message);
        if (messages.size() > MAX_MESSAGES) {
            messages = messages.subList(messages.size() - MAX_MESSAGES, messages.size());
        }
        redisTemplate.opsForValue().set(key(sessionId),
                ChatMessageSerializer.messagesToJson(messages), TTL);
    }

    /**
     * 获取会话全部历史消息。
     *
     * @param sessionId 练习会话 ID
     * @return 历史消息列表，无历史时返回空列表
     */
    public List<ChatMessage> get(Long sessionId) {
        String json = redisTemplate.opsForValue().get(key(sessionId));
        if (json == null) {
            return new ArrayList<>();
        }
        return ChatMessageDeserializer.messagesFromJson(json);
    }

    /**
     * 清除指定会话的对话记忆。
     * <p>
     * 通常在会话结束时调用。
     * </p>
     *
     * @param sessionId 练习会话 ID
     */
    public void clear(Long sessionId) {
        redisTemplate.delete(key(sessionId));
    }

    /** 构造 Redis key */
    private String key(Long sessionId) {
        return KEY_PREFIX + sessionId;
    }
}
