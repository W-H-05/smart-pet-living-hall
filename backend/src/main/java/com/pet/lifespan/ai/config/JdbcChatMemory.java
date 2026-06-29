package com.pet.lifespan.ai.config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 基于JDBC(MySQL)的对话记忆实现
 * 将消息类型和内容序列化为JSON存储在chat_memory表中，读取时重建Message对象
 */
@Slf4j
public class JdbcChatMemory implements ChatMemory {

    private static final int MAX_MESSAGES = 10;

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public JdbcChatMemory(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void add(String conversationId, List<Message> messages) {
        for (Message message : messages) {
            saveMessage(conversationId, message);
        }
    }

    @Override
    public List<Message> get(String conversationId) {
        try {
            List<String> contents = jdbcTemplate.queryForList(
                    "SELECT content FROM chat_memory WHERE conversation_id = ? ORDER BY create_time DESC LIMIT ?",
                    String.class, conversationId, MAX_MESSAGES);

            List<Message> messages = new ArrayList<>();
            for (String content : contents) {
                Message message = deserializeMessage(content);
                if (message != null) {
                    messages.add(message);
                }
            }
            Collections.reverse(messages);
            return messages;
        } catch (Exception e) {
            log.error("查询对话记忆失败", e);
            return Collections.emptyList();
        }
    }

    @Override
    public void clear(String conversationId) {
        jdbcTemplate.update("DELETE FROM chat_memory WHERE conversation_id = ?", conversationId);
    }

    private void saveMessage(String conversationId, Message message) {
        try {
            Map<String, Object> data = Map.of(
                    "type", message.getMessageType().name(),
                    "content", message.getText() != null ? message.getText() : ""
            );
            String content = objectMapper.writeValueAsString(data);
            jdbcTemplate.update(
                    "INSERT INTO chat_memory (id, conversation_id, content, create_time) VALUES (?, ?, ?, ?)",
                    UUID.randomUUID().toString(), conversationId, content, LocalDateTime.now());
        } catch (JsonProcessingException e) {
            log.error("序列化对话消息失败", e);
        }
    }

    @SuppressWarnings("unchecked")
    private Message deserializeMessage(String content) {
        try {
            Map<String, Object> data = objectMapper.readValue(content, Map.class);
            String type = (String) data.get("type");
            String text = (String) data.get("content");

            if (type == null || text == null) return null;

            if (MessageType.USER.name().equals(type)) {
                return new UserMessage(text);
            } else if (MessageType.ASSISTANT.name().equals(type)) {
                return new AssistantMessage(text);
            }
            return null;
        } catch (JsonProcessingException e) {
            log.error("反序列化对话消息失败", e);
            return null;
        }
    }
}