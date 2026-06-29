package com.pet.lifespan.ai.dto;

import lombok.Data;

import java.util.List;

/**
 * AI对话请求
 */
@Data
public class ChatRequest {

    /** 问题内容 */
    private String question;

    /** 会话ID，多轮对话时传入 */
    private String sessionId;

    /** 宠物ID，用于个性化回答 */
    private Long petId;

    /** 检索到的知识片段（前端调试用，平时留空会自动检索） */
    private List<String> knowledgeFragments;
}