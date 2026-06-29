package com.pet.lifespan.ai.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * RAG知识库配置属性
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "rag")
public class RagConfig {

    /** 文本分块大小 */
    private Integer chunkSize = 500;

    /** 分块重叠字符数 */
    private Integer chunkOverlap = 100;

    /** 检索返回Top-K数量 */
    private Integer topK = 5;

    /** 相似度阈值 */
    private Double similarityThreshold = 0.7;

    /** 知识库文件路径 */
    private String knowledgePath = "D:/jobs/smart-pet-living-hall/storage/docs/knowledge/";

    /** 会话缓存TTL（秒） */
    private Long sessionTtl = 3600L;

    /** 向量存储持久化文件路径（JSON格式） */
    private String vectorStorePath = "D:/jobs/smart-pet-living-hall/storage/vector-store.json";
}