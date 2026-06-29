package com.pet.lifespan.ai.service;

import java.util.List;
import java.util.Map;

/**
 * 知识库向量化服务接口
 */
public interface KnowledgeBaseService {

    /**
     * 全量向量化：异步执行，立即返回任务状态
     */
    Map<String, Object> fullVectorize();

    /**
     * 查询全量向量化进度
     */
    Map<String, Object> getVectorizeStatus();

    /**
     * 增量向量化：向量化单个文件
     */
    Map<String, Object> incrementalVectorize(String filePath);

    /**
     * 语义检索：根据问题向量检索最相关的知识片段
     */
    List<Map<String, Object>> search(String query, int topK);

    /**
     * 列出知识库目录中的所有文件及其状态
     */
    List<Map<String, Object>> listFiles();
}