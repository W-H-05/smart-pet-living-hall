package com.pet.lifespan.ai.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;

/**
 * AI配置类 - ChatModel和EmbeddingModel由Spring AI自动配置
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class AiConfig {

    private final RagConfig ragConfig;

    @Bean
    public VectorStore vectorStore(EmbeddingModel embeddingModel) {
        Path storePath = Paths.get(ragConfig.getVectorStorePath());
        SimpleVectorStore store = SimpleVectorStore.builder(embeddingModel).build();

        // 启动时尝试从文件恢复向量数据
        if (Files.exists(storePath) && Files.isReadable(storePath)) {
            try {
                store.load(storePath.toFile());
                log.info("向量存储已从文件恢复: {} (大小: {} bytes)", storePath, Files.size(storePath));
            } catch (IOException e) {
                log.error("加载向量存储文件失败: {}，将使用空向量存储", storePath, e);
            }
        } else {
            log.info("向量存储文件不存在，将使用空向量存储: {}", storePath);
        }

        return store;
    }

    /**
     * JDBC对话记忆 - 存储在MySQL中，最多保留最近10条消息
     */
    @Bean
    public ChatMemory chatMemory(JdbcTemplate jdbcTemplate) {
        return new JdbcChatMemory(jdbcTemplate);
    }

    /**
     * 消息记忆Advisor - 上下文窗口最大10条消息（由JdbcChatMemory内部控制）
     */
    @Bean
    public MessageChatMemoryAdvisor chatMemoryAdvisor(ChatMemory chatMemory) {
        return MessageChatMemoryAdvisor.builder(chatMemory).build();
    }

    /**
     * 自定义RestClient.Builder，配置HTTP超时（解决embedding API调用超时问题）
     * DashScope embedding API默认15秒超时，大文件向量化需要更长时间
     */
    @Bean
    @Primary
    public RestClient.Builder restClientBuilder() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(30));
        factory.setReadTimeout(Duration.ofSeconds(120));
        return RestClient.builder().requestFactory(factory);
    }
}