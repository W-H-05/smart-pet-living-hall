package com.pet.lifespan.ai.service.impl;

import com.pet.lifespan.ai.config.RagConfig;
import com.pet.lifespan.ai.service.KnowledgeBaseService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class KnowledgeBaseServiceImpl implements KnowledgeBaseService {

    private final VectorStore vectorStore;
    private final RagConfig ragConfig;

    /** 单文件最大2MB，超过此大小拒绝处理（避免embedding向量撑爆内存） */
    private static final long MAX_FILE_SIZE = 2 * 1024 * 1024;

    /** 向量化批次大小：每批添加到向量库的文档数（text-embedding-v3单次最多10条文本） */
    private static final int BATCH_SIZE = 10;

    /** 已向量化文件追踪：fileName -> 向量化时间戳 */
    private final Map<String, Long> vectorizedFiles = new ConcurrentHashMap<>();

    private final ObjectMapper objectMapper = new ObjectMapper();

    // ====== 异步任务进度追踪 ======
    /** 当前是否有向量化任务正在运行 */
    private final AtomicBoolean running = new AtomicBoolean(false);
    /** 进度状态：IDLE/RUNNING/SUCCESS/FAILED */
    private final AtomicReference<String> status = new AtomicReference<>("IDLE");
    /** 进度消息 */
    private volatile String progressMessage = "";
    /** 当前处理的文件序号 */
    private final AtomicInteger currentFileIndex = new AtomicInteger(0);
    /** 总文件数 */
    private final AtomicInteger totalFiles = new AtomicInteger(0);
    /** 当前文件的批次号 */
    private final AtomicInteger currentBatch = new AtomicInteger(0);
    /** 当前文件的总批次数 */
    private final AtomicInteger totalBatches = new AtomicInteger(0);
    /** 累计 chunk 数 */
    private final AtomicInteger totalChunks = new AtomicInteger(0);
    /** 错误信息 */
    private volatile String errorMessage = "";

    /** 启动时从文件恢复已向量化记录 */
    @PostConstruct
    public void init() {
        Path trackingPath = getTrackingFilePath();
        if (Files.exists(trackingPath)) {
            try {
                String json = Files.readString(trackingPath);
                Map<String, Long> loaded = objectMapper.readValue(json, new TypeReference<Map<String, Long>>() {});
                vectorizedFiles.putAll(loaded);
                log.info("已向量化记录已恢复: {} 个文件", loaded.size());
            } catch (IOException e) {
                log.warn("恢复向量化记录失败: {}", trackingPath, e);
            }
        }
    }

    /** 获取追踪文件路径 */
    private Path getTrackingFilePath() {
        String storePath = ragConfig.getVectorStorePath();
        return Paths.get(storePath.replace(".json", "-tracking.json"));
    }

    /** 持久化向量化记录 */
    private void persistTracking() {
        try {
            Path trackingPath = getTrackingFilePath();
            Files.createDirectories(trackingPath.getParent());
            Files.writeString(trackingPath, objectMapper.writeValueAsString(vectorizedFiles));
        } catch (IOException e) {
            log.warn("持久化向量化记录失败", e);
        }
    }

    @Override
    public Map<String, Object> fullVectorize() {
        Map<String, Object> result = new HashMap<>();

        // 防止重复触发
        if (running.get()) {
            result.put("success", false);
            result.put("message", "向量化任务正在运行中，请等待完成");
            result.put("status", status.get());
            result.put("progress", buildProgressMap());
            return result;
        }

        // 扫描文件，确认有文件可处理
        try {
            Path knowledgePath = Paths.get(ragConfig.getKnowledgePath());
            if (!Files.exists(knowledgePath)) {
                Files.createDirectories(knowledgePath);
                result.put("success", true);
                result.put("message", "知识库目录已创建，请放入知识文件后重新执行");
                return result;
            }
            List<Path> files = new ArrayList<>();
            Files.walkFileTree(knowledgePath, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                    String name = file.toString().toLowerCase();
                    if (name.endsWith(".txt") || name.endsWith(".md")) {
                        files.add(file);
                    }
                    return FileVisitResult.CONTINUE;
                }
            });
            if (files.isEmpty()) {
                result.put("success", true);
                result.put("message", "知识库目录为空，没有找到.txt或.md文件");
                return result;
            }

            // 初始化进度
            running.set(true);
            status.set("RUNNING");
            progressMessage = "开始全量向量化，共 " + files.size() + " 个文件";
            errorMessage = "";
            currentFileIndex.set(0);
            totalFiles.set(files.size());
            currentBatch.set(0);
            totalBatches.set(0);
            totalChunks.set(0);

            // 异步执行向量化
            CompletableFuture.runAsync(() -> executeFullVectorizeAsync(files));

            result.put("success", true);
            result.put("message", "全量向量化已启动，共 " + files.size() + " 个文件");
            result.put("status", "RUNNING");
            result.put("progress", buildProgressMap());
        } catch (Exception e) {
            log.error("启动全量向量化失败", e);
            running.set(false);
            status.set("FAILED");
            errorMessage = e.getMessage();
            result.put("success", false);
            result.put("message", "启动失败: " + e.getMessage());
        }
        return result;
    }

    /** 异步执行全量向量化（后台线程） */
    private void executeFullVectorizeAsync(List<Path> files) {
        int totalChunkCount = 0;
        int successCount = 0;
        List<String> failedFiles = new ArrayList<>();
        long startTime = System.currentTimeMillis();
        try {
            log.info("====== 全量向量化异步任务开始, 共 {} 个文件 ======", files.size());
            for (int i = 0; i < files.size(); i++) {
                Path file = files.get(i);
                currentFileIndex.set(i + 1);
                currentBatch.set(0);
                totalBatches.set(0);
                progressMessage = "处理文件 " + (i + 1) + "/" + files.size() + ": " + file.getFileName();
                log.info("------ 开始处理文件 [{}/{}]: {} ------", i + 1, files.size(), file.getFileName());
                long fileStart = System.currentTimeMillis();
                try {
                    int chunks = vectorizeFile(file);
                    totalChunkCount += chunks;
                    successCount++;
                    log.info("------ 文件完成: {} -> {} 个分块, 耗时 {}ms ------",
                            file.getFileName(), chunks, System.currentTimeMillis() - fileStart);
                } catch (OutOfMemoryError oom) {
                    log.error("向量化OOM: {}", file.getFileName());
                    failedFiles.add(file.getFileName() + ": 文件过大导致内存溢出");
                    System.gc();
                } catch (Exception e) {
                    String errMsg = file.getFileName() + ": " + e.getMessage();
                    failedFiles.add(errMsg);
                    log.error("向量化失败: {}", errMsg, e);
                }
            }

            // 持久化
            if (totalChunkCount > 0) {
                persistVectorStore();
            }

            status.set("SUCCESS");
            progressMessage = failedFiles.isEmpty()
                    ? "全量向量化完成，共处理 " + files.size() + " 个文件，生成 " + totalChunkCount + " 个分块"
                    : "向量化完成（" + successCount + "/" + files.size() + " 成功），失败：" + String.join("; ", failedFiles);
            log.info("====== 全量向量化异步任务结束: 成功 {}, 失败 {}, 总分块 {}, 总耗时 {}ms ======",
                    successCount, failedFiles.size(), totalChunkCount, System.currentTimeMillis() - startTime);
        } catch (Throwable t) {
            status.set("FAILED");
            errorMessage = t.getMessage();
            progressMessage = "向量化失败: " + t.getMessage();
            log.error("====== 全量向量化异步任务异常 ======", t);
        } finally {
            running.set(false);
        }
    }

    @Override
    public Map<String, Object> getVectorizeStatus() {
        Map<String, Object> result = new HashMap<>();
        result.put("status", status.get());
        result.put("running", running.get());
        result.put("message", progressMessage);
        if (!errorMessage.isEmpty()) {
            result.put("error", errorMessage);
        }
        result.put("progress", buildProgressMap());
        return result;
    }

    /** 构建进度信息 Map */
    private Map<String, Object> buildProgressMap() {
        Map<String, Object> p = new HashMap<>();
        p.put("currentFile", currentFileIndex.get());
        p.put("totalFiles", totalFiles.get());
        p.put("currentBatch", currentBatch.get());
        p.put("totalBatches", totalBatches.get());
        p.put("totalChunks", totalChunks.get());
        // 整体进度百分比：基于已完成的文件数
        int tf = totalFiles.get();
        int cf = currentFileIndex.get();
        int percent = tf > 0 ? Math.min(100, cf * 100 / tf) : 0;
        p.put("percent", percent);
        return p;
    }

    @Override
    public Map<String, Object> incrementalVectorize(String filePath) {
        Map<String, Object> result = new HashMap<>();
        try {
            Path path = Paths.get(filePath);
            if (!Files.exists(path)) {
                result.put("success", false);
                result.put("message", "文件不存在: " + filePath);
                return result;
            }
            int chunks = vectorizeFile(path);
            result.put("success", true);
            result.put("message", "增量向量化完成，生成" + chunks + "个分块");
            result.put("fileName", path.getFileName().toString());
            result.put("chunkCount", chunks);

            // 持久化向量数据
            if (chunks > 0) {
                persistVectorStore();
            }
        } catch (OutOfMemoryError oom) {
            log.error("增量向量化OOM: {}", filePath);
            result.put("success", false);
            result.put("message", "文件过大导致内存溢出，请缩减文件大小");
            System.gc();
        } catch (Exception e) {
            log.error("增量向量化失败", e);
            result.put("success", false);
            result.put("message", "向量化失败: " + e.getMessage());
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> search(String query, int topK) {
        List<Document> documents = vectorStore.similaritySearch(
                SearchRequest.builder().query(query).topK(topK).build());

        return documents.stream().map(doc -> {
            Map<String, Object> item = new HashMap<>();
            item.put("content", doc.getText());
            item.put("metadata", doc.getMetadata());
            item.put("similarity", doc.getMetadata().getOrDefault("distance", 0));
            return item;
        }).collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> listFiles() {
        List<Map<String, Object>> files = new ArrayList<>();
        try {
            Path knowledgePath = Paths.get(ragConfig.getKnowledgePath());
            if (!Files.exists(knowledgePath)) {
                return files;
            }

            Files.walkFileTree(knowledgePath, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                    String name = file.getFileName().toString().toLowerCase();
                    if (name.endsWith(".txt") || name.endsWith(".md")) {
                        String fileName = file.getFileName().toString();
                        Map<String, Object> info = new HashMap<>();
                        info.put("name", fileName);
                        info.put("size", formatSize(attrs.size()));
                        info.put("sizeBytes", attrs.size());
                        info.put("lastModified", attrs.lastModifiedTime().toString());
                        info.put("category", detectCategory(fileName));
                        // 检查是否已向量化
                        info.put("vectorized", vectorizedFiles.containsKey(fileName));
                        files.add(info);
                    }
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException e) {
            log.error("列出知识文件失败", e);
        }
        return files;
    }

    /**
     * 向量化单个文件 - 流式分块处理，避免OOM
     *
     * 内存策略：
     * 1. 文件大小限制2MB，最多约5000个chunk（500字节/chunk），embedding约20MB
     * 2. 不预创建全部chunk的List，而是逐个生成chunk、分批提交
     * 3. 每批20个文档提交后立即clear，释放中间对象
     * 4. 处理完文件后清空content引用并触发GC
     */
    private int vectorizeFile(Path filePath) throws IOException {
        long fileSize = Files.size(filePath);
        log.info("开始读取文件: {} (大小: {})", filePath.getFileName(), formatSize(fileSize));
        if (fileSize > MAX_FILE_SIZE) {
            throw new IOException("文件过大（" + formatSize(fileSize) + "），最大支持" + formatSize(MAX_FILE_SIZE) + "。请缩减文件大小后重试");
        }
        if (fileSize == 0) {
            log.warn("文件为空，跳过: {}", filePath.getFileName());
            return 0;
        }

        String fileName = filePath.getFileName().toString();
        int chunkSize = ragConfig.getChunkSize();
        int overlap = ragConfig.getChunkOverlap();
        String category = detectCategory(fileName);

        // 流式读取文件
        StringBuilder contentBuilder = new StringBuilder((int) fileSize + 100);
        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                contentBuilder.append(line).append('\n');
            }
        }
        String content = contentBuilder.toString();
        contentBuilder.setLength(0); // 释放StringBuilder内部buffer
        log.info("文件读取完成: {} ({} 字符), 分类: {}", fileName, content.length(), category);

        if (content.isBlank()) {
            log.warn("文件内容为空，跳过: {}", fileName);
            return 0;
        }
        // 用与实际分块相同的算法预扫描，得到准确的 chunk 数
        int estimatedChunks = countChunks(content, chunkSize, overlap);
        int estimatedBatches = (estimatedChunks + BATCH_SIZE - 1) / BATCH_SIZE;
        totalBatches.set(estimatedBatches);
        currentBatch.set(0);
        log.info("文件分块预估: {} 个 chunk, {} 个批次", estimatedChunks, estimatedBatches);

        int totalChunks = 0;
        int batchIndex = 0;
        int start = 0;
        List<Document> batch = new ArrayList<>(BATCH_SIZE);

        // 流式分块：不预建List，逐个生成chunk立即包装为Document
        while (start < content.length()) {
            int end = Math.min(start + chunkSize, content.length());
            // 尽量在句号、换行处断开
            if (end < content.length()) {
                int breakPoint = findBreakPoint(content, end - overlap, end);
                if (breakPoint > start) {
                    end = breakPoint;
                }
            }

            String chunkText = content.substring(start, end).trim();
            if (end == content.length()) {
                break;
            }
            start = end - overlap;
            if (start < 0) start = end;

            Document doc = new Document(chunkText);
            doc.getMetadata().put("source", fileName);
            doc.getMetadata().put("chunk_index", totalChunks);
            doc.getMetadata().put("category", category);
            batch.add(doc);
            totalChunks++;

            // 批次满时提交到向量库（带超时，防止embedding API hang住）
            if (batch.size() >= BATCH_SIZE) {
                batchIndex++;
                currentBatch.set(batchIndex);
                this.totalChunks.addAndGet(batch.size());
                int progress = estimatedBatches > 0 ? (batchIndex * 100 / estimatedBatches) : 100;
                progressMessage = "文件 " + currentFileIndex.get() + "/" + totalFiles.get()
                        + " (" + fileName + ") 批次 " + batchIndex + "/" + estimatedBatches + " (" + progress + "%)";
                log.info(">> 提交批次 {}/{} ({}%) 到向量库: 文件={}, 文档数={}",
                        batchIndex, estimatedBatches, progress, fileName, batch.size());
                long batchStart = System.currentTimeMillis();
                addBatchWithTimeout(new ArrayList<>(batch), fileName);
                log.info(">> 批次 {}/{} 完成, 耗时 {}ms",
                        batchIndex, estimatedBatches, System.currentTimeMillis() - batchStart);
                batch.clear();
                // 每100个chunk触发一次GC建议
                if (totalChunks % 100 == 0) {
                    System.gc();
                }
            }

            if (start >= content.length()) break;
        }

        // 提交剩余文档
        if (!batch.isEmpty()) {
            batchIndex++;
            currentBatch.set(batchIndex);
            this.totalChunks.addAndGet(batch.size());
            int progress = estimatedBatches > 0 ? (batchIndex * 100 / estimatedBatches) : 100;
            log.info(">> 提交剩余批次 {}/{} ({}%) 到向量库: 文件={}, 文档数={}",
                    batchIndex, estimatedBatches, progress, fileName, batch.size());
            long batchStart = System.currentTimeMillis();
            addBatchWithTimeout(new ArrayList<>(batch), fileName);
            log.info(">> 剩余批次 {}/{} 完成, 耗时 {}ms", batchIndex, estimatedBatches,
                    System.currentTimeMillis() - batchStart);
            batch.clear();
        }

        // 释放content引用，触发GC
        content = null;
        System.gc();

        // 记录已向量化
        vectorizedFiles.put(fileName, System.currentTimeMillis());
        persistTracking();

        log.info("向量化完成: {} -> {}个chunk ({} batches)", fileName, totalChunks, batchIndex);
        return totalChunks;
    }

    /**
     * 带超时的批次向量化提交，防止embedding API hang住整个流程
     * 单批超时120秒，超时后抛出IOException让上层捕获并记录失败
     */
    private void addBatchWithTimeout(List<Document> batch, String fileName) throws IOException {
        try {
            CompletableFuture.runAsync(() -> {
                log.debug("开始调用 vectorStore.add(), 文档数={}", batch.size());
                vectorStore.add(batch);
                log.debug("vectorStore.add() 返回, 文档数={}", batch.size());
            }).get(120, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            log.error("批次向量化超时(120s): {} ({}个文档)", fileName, batch.size());
            throw new IOException("向量化超时，请检查DashScope API网络连接后重试");
        } catch (Exception e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            log.error("批次向量化异常: {} - {}: {}", fileName, cause.getClass().getSimpleName(), cause.getMessage());
            throw new IOException("向量化失败: " + cause.getMessage());
        }
    }

    private String formatSize(long bytes) {
        if (bytes < 1024) return bytes + "B";
        if (bytes < 1024 * 1024) return String.format("%.1fKB", bytes / 1024.0);
        return String.format("%.1fMB", bytes / (1024.0 * 1024.0));
    }

    private int findBreakPoint(String text, int from, int to) {
        for (int i = to - 1; i >= from; i--) {
            char c = text.charAt(i);
            if (c == '\n' || c == '。' || c == '！' || c == '？' || c == '.') {
                return i + 1;
            }
        }
        return -1;
    }

    /**
     * 预扫描内容，用与实际分块完全相同的算法统计 chunk 数量。
     * 用于在向量化前给出准确的批次预估和进度百分比。
     */
    private int countChunks(String content, int chunkSize, int overlap) {
        int count = 0;
        int start = 0;
        while (start < content.length()) {
            int end = Math.min(start + chunkSize, content.length());
            if (end < content.length()) {
                int breakPoint = findBreakPoint(content, end - overlap, end);
                if (breakPoint > start) {
                    end = breakPoint;
                }
            }
            count++;
            if (end == content.length()) {
                break;  // 已处理到末尾
            }
            start = end - overlap;
            if (start < 0) start = end;
            if (start >= content.length()) break;
        }
        return count;
    }

    private String detectCategory(String fileName) {
        String lower = fileName.toLowerCase();
        if (lower.contains("breed") || lower.contains("品种")) return "BREED_CARE";
        if (lower.contains("groom") || lower.contains("洗护")) return "GROOMING";
        if (lower.contains("foster") || lower.contains("寄养")) return "FOSTER";
        if (lower.contains("health") || lower.contains("健康")) return "HEALTH";
        if (lower.contains("feed") || lower.contains("nutrition") || lower.contains("喂养")) return "NUTRITION";
        return "OTHER";
    }

    /**
     * 将向量存储持久化到文件，防止重启丢失
     */
    private void persistVectorStore() {
        if (vectorStore instanceof SimpleVectorStore simpleStore) {
            Path storePath = Paths.get(ragConfig.getVectorStorePath());
            try {
                Files.createDirectories(storePath.getParent());
                simpleStore.save(storePath.toFile());
                log.info("向量存储已持久化到: {} (大小: {} bytes)", storePath, Files.size(storePath));
            } catch (IOException e) {
                log.error("向量存储持久化失败: {}", storePath, e);
            }
        } else {
            log.warn("向量存储类型不是 SimpleVectorStore，跳过文件持久化");
        }
    }
}
