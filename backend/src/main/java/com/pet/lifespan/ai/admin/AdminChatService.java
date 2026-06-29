package com.pet.lifespan.ai.admin;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pet.lifespan.ai.dto.ChatRequest;
import com.pet.lifespan.ai.dto.ChatResponse;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;
import reactor.core.publisher.Flux;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 管理员AI对话服务
 *
 * 流式响应策略（v2 实时流式 + CHART缓冲）：
 * 1. 使用状态机实时处理每个chunk：文本即时输出，CHART块缓冲到完整后再输出
 * 2. 状态机：NORMAL(即时输出) <-> CHART_BUFFERING(缓冲中)
 * 3. CHART块完整后经过JSON验证修复，确保100%正确
 * 4. timeout 180秒，覆盖工具调用+模型生成的完整周期
 *
 * 格式保障三层：
 *   ChartDataBuilder紧凑JSON → 后端CHART验证修复 → 前端tryRepairJson容错
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminChatService {

    private final DashScopeChatModel dashScopeChatModel;
    private final AdminToolService adminToolService;
    private final MessageChatMemoryAdvisor chatMemoryAdvisor;

    private String systemPrompt;
    private ChatClient chatClient;
    private static final ObjectMapper objectMapper = new ObjectMapper();

    private static final Duration IDLE_TIMEOUT = Duration.ofSeconds(180);

    // CHART块匹配：兼容 type="xxx" 前后有空格的情况
    private static final Pattern CHART_START = Pattern.compile("<!--CHART\\s+type=\"(\\w+)\"\\s*-->");
    private static final String CHART_END = "<!--/CHART-->";

    @PostConstruct
    public void init() {
        try {
            ClassPathResource resource = new ClassPathResource("prompts/admin-assistant.st");
            systemPrompt = StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
            log.info("管理员AI助手系统提示词加载成功，长度: {} 字符", systemPrompt.length());
        } catch (Exception e) {
            log.error("加载管理员AI助手系统提示词失败", e);
            systemPrompt = "你是一位专业的宠物生活馆智能管理员助手。";
        }

        try {
            this.chatClient = ChatClient.builder(dashScopeChatModel)
                    .defaultSystem(systemPrompt)
                    .defaultTools(adminToolService)
                    .defaultAdvisors(chatMemoryAdvisor, new SimpleLoggerAdvisor())
                    .build();
            log.info("管理员AI助手ChatClient初始化完成");
        } catch (Exception e) {
            log.error("管理员AI助手ChatClient初始化失败", e);
            this.chatClient = ChatClient.builder(dashScopeChatModel)
                    .defaultSystem(systemPrompt)
                    .defaultAdvisors(chatMemoryAdvisor, new SimpleLoggerAdvisor())
                    .build();
            log.warn("管理员AI助手已降级为基础对话模式");
        }
    }

    public ChatResponse chat(ChatRequest request) {
        log.info("管理端AI对话: {}", request.getQuestion());
        try {
            String answer = chatClient.prompt()
                    .user(request.getQuestion())
                    .advisors(a -> a.param(ChatMemory.CONVERSATION_ID,
                            request.getSessionId() != null ? request.getSessionId() : "default"))
                    .call()
                    .content();
            return ChatResponse.builder()
                    .answer(answer != null ? answer : "抱歉，我无法处理这个请求。")
                    .sessionId(request.getSessionId())
                    .build();
        } catch (Exception e) {
            log.error("AI对话异常", e);
            return ChatResponse.builder()
                    .answer("AI服务暂时不可用，请稍后重试。")
                    .sessionId(request.getSessionId())
                    .build();
        }
    }

    /**
     * 流式AI对话 - v2 实时流式 + CHART缓冲
     *
     * 状态机：
     *   NORMAL: 逐行即时输出，遇到 <!--CHART 开始标记进入缓冲模式
     *   CHART_BUFFERING: 缓冲所有内容直到遇到 <!--/CHART-->，然后验证修复并输出
     *
     * 前端120秒超时，后端180秒超时（留60秒缓冲）
     */
    public Flux<String> chatStream(String question, String sessionId) {
        log.info("管理端AI对话(流式): {}", question);

        if (question == null || question.trim().isEmpty()) {
            return Flux.just("请输入您的问题。");
        }

        try {
            return doChatStream(question, sessionId);
        } catch (Exception e) {
            log.error("AI流式对话启动失败", e);
            return Flux.just("AI服务启动失败，请稍后重试。", "[DONE]");
        }
    }

    private Flux<String> doChatStream(String question, String sessionId) {

        final StringBuilder errorMsgHolder = new StringBuilder();
        // 行缓冲：累积不完整的行
        final StringBuilder lineBuf = new StringBuilder();
        // CHART缓冲：累积CHART块内容
        final StringBuilder chartBuf = new StringBuilder();
        // 状态标记
        final boolean[] inChart = {false};
        // 已输出字符数统计
        final int[] emittedCount = {0};

        Flux<String> aiStream = chatClient.prompt()
                .user(question)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID,
                        sessionId != null ? sessionId : "default"))
                .stream()
                .content()
                .doOnSubscribe(s -> log.info("AI流式对话开始推送"))
                .timeout(IDLE_TIMEOUT)
                .doOnError(e -> {
                    errorMsgHolder.append(e.getClass().getSimpleName())
                            .append(": ").append(e.getMessage());
                    log.error("aiStream异常: {}", errorMsgHolder);
                });

        // 核心：concatMap 逐chunk处理，状态机控制输出
        return aiStream
                .concatMap(chunk -> {
                    List<String> emissions = processChunk(chunk, lineBuf, chartBuf, inChart, emittedCount);
                    return Flux.fromIterable(emissions);
                })
                .concatWith(Flux.defer(() -> {
                    // 流结束，flush残留数据
                    List<String> tail = new ArrayList<>();
                    flushRemaining(lineBuf, chartBuf, inChart, tail);
                    // 追加错误信息（如果有）
                    String errMsg = errorMsgHolder.toString();
                    if (!errMsg.isEmpty()) {
                        log.info("追加错误提示: {}", errMsg);
                        tail.add("\n\n---\n⚠️ AI服务异常（" + errMsg + "），请稍后重试。\n");
                    }
                    tail.add("[DONE]");
                    log.info("流式对话完成，共输出 {} 字符，{} 个片段", emittedCount[0], tail.size());
                    return Flux.fromIterable(tail);
                }))
                .onErrorResume(e -> {
                    log.error("流式对话异常终止: {} - {}", e.getClass().getSimpleName(), e.getMessage());
                    return Flux.just(
                            "\n\n---\n⚠️ AI服务暂时不可用，请稍后重试。\n",
                            "[DONE]"
                    );
                });
    }

    /**
     * 处理单个chunk，返回待输出的行列表
     *
     * 状态机逻辑：
     * - NORMAL模式：逐行检查是否包含 <!--CHART，包含则进入缓冲模式
     * - CHART_BUFFERING模式：缓冲所有行，直到遇到 <!--/CHART-->，然后验证修复并输出
     */
    private List<String> processChunk(String chunk, StringBuilder lineBuf,
                                       StringBuilder chartBuf, boolean[] inChart,
                                       int[] emittedCount) {
        List<String> results = new ArrayList<>();
        if (chunk == null || chunk.isEmpty()) return results;

        lineBuf.append(chunk);

        while (true) {
            int nlIdx = lineBuf.indexOf("\n");
            if (nlIdx == -1) break;

            String line = lineBuf.substring(0, nlIdx);
            lineBuf.delete(0, nlIdx + 1);

            if (inChart[0]) {
                // CHART缓冲模式：累积所有行
                chartBuf.append(line).append("\n");
                // 检查是否遇到CHART结束标记
                if (line.contains(CHART_END)) {
                    // CHART块完整，验证修复后输出
                    String repaired = validateAndRepairChartBlock(chartBuf.toString());
                    results.add(repaired);
                    emittedCount[0] += repaired.length();
                    chartBuf.setLength(0);
                    inChart[0] = false;
                    log.debug("CHART块输出完成，长度: {}", repaired.length());
                }
            } else {
                // NORMAL模式：检查是否包含CHART开始标记
                Matcher m = CHART_START.matcher(line);
                if (m.find()) {
                    // 先输出CHART标记之前的文本部分
                    int chartIdx = m.start();
                    if (chartIdx > 0) {
                        String before = line.substring(0, chartIdx);
                        if (!before.isBlank()) {
                            results.add(before + "\n");
                            emittedCount[0] += before.length() + 1;
                        }
                    }
                    // 检查CHART是否在同一行内结束
                    int endIdx = line.indexOf(CHART_END, m.end());
                    if (endIdx >= 0) {
                        // 同一行内完整CHART块，直接验证修复输出
                        String fullChart = line.substring(chartIdx, endIdx + CHART_END.length());
                        String repaired = validateAndRepairChartBlock(fullChart);
                        results.add(repaired);
                        emittedCount[0] += repaired.length();
                        // 输出CHART块之后的文本
                        String after = line.substring(endIdx + CHART_END.length());
                        if (!after.isBlank()) {
                            results.add(after + "\n");
                            emittedCount[0] += after.length() + 1;
                        }
                    } else {
                        // CHART跨行，进入缓冲模式
                        chartBuf.append(line.substring(chartIdx)).append("\n");
                        inChart[0] = true;
                    }
                } else {
                    // 普通文本行，即时输出
                    results.add(line + "\n");
                    emittedCount[0] += line.length() + 1;
                }
            }
        }
        return results;
    }

    /**
     * flush残留数据：流结束时处理行缓冲和CHART缓冲中的残留
     */
    private void flushRemaining(StringBuilder lineBuf, StringBuilder chartBuf,
                                 boolean[] inChart, List<String> out) {
        // 先处理行缓冲中的残留
        if (lineBuf.length() > 0) {
            String remaining = lineBuf.toString();
            lineBuf.setLength(0);

            if (inChart[0]) {
                chartBuf.append(remaining);
            } else {
                // 检查是否有CHART开始标记
                Matcher m = CHART_START.matcher(remaining);
                if (m.find()) {
                    int chartIdx = m.start();
                    if (chartIdx > 0) {
                        out.add(remaining.substring(0, chartIdx) + "\n");
                    }
                    chartBuf.append(remaining.substring(chartIdx));
                    inChart[0] = true;
                } else {
                    out.add(remaining + "\n");
                }
            }
        }

        // 处理CHART缓冲中的残留
        if (chartBuf.length() > 0) {
            String chartContent = chartBuf.toString();
            chartBuf.setLength(0);
            inChart[0] = false;

            // 检查CHART是否完整
            if (chartContent.contains(CHART_END)) {
                String repaired = validateAndRepairChartBlock(chartContent);
                out.add(repaired);
            } else if (chartContent.contains("<!--CHART")) {
                // 不完整的CHART块，尝试修复
                log.warn("flush时发现不完整CHART块，尝试修复");
                String repaired = validateAndRepairChartBlock(chartContent);
                out.add(repaired);
            } else {
                // 纯文本
                out.add(chartContent);
            }
        }
    }

    // ==================== CHART块验证与修复 ====================

    private int countChartBlocks(String content) {
        int count = 0;
        int idx = 0;
        while ((idx = content.indexOf("<!--CHART", idx)) != -1) {
            count++;
            idx += 9;
        }
        return count;
    }

    /**
     * 验证并修复单个CHART块
     *
     * 处理流程：
     * 1. 用正则提取 type 和 JSON 内容（兼容前后空格）
     * 2. 验证JSON是否合法
     * 3. 损坏的JSON尝试修复：去markdown标记、压缩空白、提取JSON对象、修复常见错误
     * 4. 无法修复的替换为错误提示表格
     */
    private String validateAndRepairChartBlock(String chartBlock) {
        // 先去除块内换行，统一处理
        String cleaned = chartBlock.replace("\n", " ").replace("\r", " ");

        Matcher m = CHART_START.matcher(cleaned);
        if (!m.find()) {
            // 无法匹配CHART开始标记，尝试从内容中提取JSON
            log.warn("CHART块开始标记格式异常，尝试提取JSON: {}", cleaned.substring(0, Math.min(80, cleaned.length())));
            return tryExtractAndRebuildChart(cleaned);
        }

        String chartType = m.group(1);
        int jsonStart = m.end();
        int jsonEnd = cleaned.indexOf(CHART_END, jsonStart);

        if (jsonEnd < 0) {
            // 没有结束标记，尝试提取JSON
            String jsonCandidate = cleaned.substring(jsonStart).trim();
            return tryBuildChart(chartType, jsonCandidate);
        }

        String jsonStr = cleaned.substring(jsonStart, jsonEnd).trim();

        // 尝试1：直接解析
        JsonNode node = tryParseJson(jsonStr);
        if (node != null) {
            return buildChartBlock(chartType, node);
        }

        // 尝试2：去除markdown代码块标记
        String noMd = stripMarkdownCodeBlock(jsonStr);
        node = tryParseJson(noMd);
        if (node != null) {
            return buildChartBlock(chartType, node);
        }

        // 尝试3：压缩多余空白
        String compacted = noMd.replaceAll("\\s{2,}", " ").trim();
        node = tryParseJson(compacted);
        if (node != null) {
            return buildChartBlock(chartType, node);
        }

        // 尝试4：提取JSON对象/数组
        String extracted = extractJsonObject(compacted);
        if (extracted != null) {
            node = tryParseJson(extracted);
            if (node != null) {
                return buildChartBlock(chartType, node);
            }
            // 修复后再试
            String repaired = quickRepairJson(extracted);
            node = tryParseJson(repaired);
            if (node != null) {
                return buildChartBlock(chartType, node);
            }
        }

        // 尝试5：修复常见JSON错误
        String repaired = quickRepairJson(compacted);
        node = tryParseJson(repaired);
        if (node != null) {
            return buildChartBlock(chartType, node);
        }

        // 完全无法修复
        log.warn("CHART块JSON无法修复，type={}，内容前100字符: {}", chartType,
                jsonStr.substring(0, Math.min(100, jsonStr.length())));
        return makeErrorChart("数据表格加载失败，请重新查询");
    }

    /**
     * 尝试从损坏的CHART块中提取JSON并重建
     */
    private String tryExtractAndRebuildChart(String text) {
        // 尝试找JSON对象
        String json = extractJsonObject(text);
        if (json == null) {
            return makeErrorChart("CHART数据格式异常，无法提取");
        }

        JsonNode node = tryParseJson(json);
        if (node != null) {
            return buildChartBlock(detectChartType(node), node);
        }

        String repaired = quickRepairJson(json);
        node = tryParseJson(repaired);
        if (node != null) {
            return buildChartBlock(detectChartType(node), node);
        }

        return makeErrorChart("CHART数据损坏，无法修复");
    }

    /**
     * 尝试构建CHART块
     */
    private String tryBuildChart(String chartType, String jsonStr) {
        JsonNode node = tryParseJson(jsonStr);
        if (node != null) return buildChartBlock(chartType, node);

        String noMd = stripMarkdownCodeBlock(jsonStr);
        node = tryParseJson(noMd);
        if (node != null) return buildChartBlock(chartType, node);

        String repaired = quickRepairJson(noMd);
        node = tryParseJson(repaired);
        if (node != null) return buildChartBlock(chartType, node);

        return makeErrorChart("数据表格解析失败，请重新查询");
    }

    /**
     * 去除markdown代码块标记
     */
    private String stripMarkdownCodeBlock(String s) {
        String t = s.trim();
        if (t.startsWith("```json")) t = t.substring(7);
        else if (t.startsWith("```")) t = t.substring(3);
        if (t.endsWith("```")) t = t.substring(0, t.length() - 3);
        return t.trim();
    }

    /**
     * 自动检测图表类型
     */
    private String detectChartType(JsonNode node) {
        if (node.has("cards")) return "stats";
        if (node.has("items") && node.has("nameKey")) return "pie";
        if (node.has("items") && node.has("xKey")) return "bar";
        if (node.has("columns") && node.has("rows")) return "table";
        return "table";
    }

    private JsonNode tryParseJson(String json) {
        try {
            return objectMapper.readTree(json);
        } catch (Exception e) {
            return null;
        }
    }

    private String buildChartBlock(String chartType, JsonNode node) {
        try {
            String compactJson = objectMapper.writeValueAsString(node);
            return "<!--CHART type=\"" + chartType + "\"-->" + compactJson + "<!--/CHART-->";
        } catch (Exception e) {
            return makeErrorChart("JSON序列化失败");
        }
    }

    private String makeErrorChart(String msg) {
        return "<!--CHART type=\"table\"-->{\"title\":\"数据提示\",\"columns\":[\"提示\"],\"rows\":[[\"" + msg + "\"]]}<!--/CHART-->";
    }

    /**
     * 从文本中提取JSON对象或数组（使用括号计数法，支持嵌套）
     */
    private String extractJsonObject(String text) {
        int braceStart = -1, braceEnd = -1;
        int bracketStart = -1, bracketEnd = -1;
        int depth = 0;
        boolean inString = false;
        boolean escape = false;

        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (escape) { escape = false; continue; }
            if (ch == '\\') { escape = true; continue; }
            if (ch == '"') { inString = !inString; continue; }
            if (inString) continue;

            if (ch == '{') {
                if (depth == 0) braceStart = i;
                depth++;
            } else if (ch == '}') {
                depth--;
                if (depth == 0 && braceStart >= 0) {
                    braceEnd = i;
                    break; // 找到最外层闭合
                }
            }
        }

        if (braceStart >= 0 && braceEnd > braceStart) {
            return text.substring(braceStart, braceEnd + 1);
        }

        // 尝试数组
        depth = 0;
        inString = false;
        escape = false;
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (escape) { escape = false; continue; }
            if (ch == '\\') { escape = true; continue; }
            if (ch == '"') { inString = !inString; continue; }
            if (inString) continue;

            if (ch == '[') {
                if (depth == 0) bracketStart = i;
                depth++;
            } else if (ch == ']') {
                depth--;
                if (depth == 0 && bracketStart >= 0) {
                    bracketEnd = i;
                    break;
                }
            }
        }

        if (bracketStart >= 0 && bracketEnd > bracketStart) {
            return text.substring(bracketStart, bracketEnd + 1);
        }

        return null;
    }

    /**
     * 快速修复常见JSON错误
     */
    private String quickRepairJson(String json) {
        String s = json;
        // key后缺少冒号接引号： "key"" → "key":"
        s = s.replaceAll("\"([a-zA-Z_]\\w*)\"\\s*\"", "\"$1\": \"");
        // key后缺少冒号接数字： "key"123 → "key":123
        s = s.replaceAll("\"([a-zA-Z_]\\w*)\"\\s*(\\d)", "\"$1\": $2");
        // key后缺少冒号接[： "key"[ → "key":[
        s = s.replaceAll("\"([a-zA-Z_]\\w*)\"\\s*\\[", "\"$1\": [");
        // key后缺少冒号接{： "key"{ → "key":{
        s = s.replaceAll("\"([a-zA-Z_]\\w*)\"\\s*\\{", "\"$1\": {");
        // ]后缺少逗号接"： ]" → ], "
        s = s.replaceAll("\\]\\s+\"", "], \"");
        // }后缺少逗号接"： }" → }, "
        s = s.replaceAll("\\}\\s+\"", "}, \"");
        // }后缺少逗号接{： }{ → },{
        s = s.replaceAll("\\}\\s*\\{", "},{");
        // ]后缺少逗号接[： ][ → ],[
        s = s.replaceAll("\\]\\s*\\[", "],[");
        // "值""值"缺少逗号
        s = s.replaceAll("\"\\s+\"", "\",\"");
        // 数字后缺少逗号接"： 123" → 123,"
        s = s.replaceAll("(\\d)\\s+\"", "$1, \"");
        // 末尾多余逗号
        s = s.replaceAll(",\\s*\\}", "}");
        s = s.replaceAll(",\\s*\\]", "]");
        return s;
    }
}