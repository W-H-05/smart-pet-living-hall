package com.pet.lifespan.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * AI对话响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatResponse {

    /** 会话ID */
    private String sessionId;

    /** AI回答内容 */
    private String answer;

    /** 引用的知识来源 */
    private List<KnowledgeSource> sources;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class KnowledgeSource {
        private String title;
        private String content;
        private Double similarity;
    }
}