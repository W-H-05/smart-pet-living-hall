package com.pet.lifespan.ai.service;

import com.pet.lifespan.ai.dto.ChatRequest;
import com.pet.lifespan.ai.dto.ChatResponse;

/**
 * RAG问答服务接口
 */
public interface RagChatService {

    /**
     * 单轮问答（无上下文）
     */
    ChatResponse chat(ChatRequest request);

    /**
     * 多轮对话（带会话上下文）
     */
    ChatResponse chatWithSession(ChatRequest request);
}