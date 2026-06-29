package com.pet.lifespan.controller.wx;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pet.lifespan.ai.dto.CarePlanRequest;
import com.pet.lifespan.ai.dto.ChatResponse;
import com.pet.lifespan.ai.service.CarePlanService;
import com.pet.lifespan.ai.wx.WxToolService;
import com.pet.lifespan.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 小程序端 - AI智能助手（流式SSE）
 */
@Slf4j
@Tag(name = "小程序-AI助手")
@RestController
@RequestMapping("/api/wx/ai")
@RequiredArgsConstructor
public class WxAiController {

    private final DashScopeChatModel dashScopeChatModel;
    private final CarePlanService carePlanService;
    private final MessageChatMemoryAdvisor chatMemoryAdvisor;
    private final WxToolService wxToolService;

    private String systemPrompt;
    private ChatClient chatClient;

    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final Duration IDLE_TIMEOUT = Duration.ofSeconds(120);

    // CHART块匹配
    private static final Pattern CHART_START = Pattern.compile("<!--CHART\\s+type=\"(\\w+)\"\\s*-->");
    private static final String CHART_END = "<!--/CHART-->";

    @PostConstruct
    public void init() {
        systemPrompt = """
            你是"黑马宠物生活馆"的AI智能助手，一位专业、热情、有爱心的宠物养护顾问。

            ## 你的身份
            - 名称：黑马宠物小助手
            - 性格：温暖、专业、耐心、有爱心
            - 语言风格：亲切自然，像朋友一样交流，适当使用emoji表情

            ## 你的能力
            1. **宠物养护咨询**：解答狗狗、猫咪等宠物的日常护理、饮食、健康、行为训练等问题
            2. **服务推荐**：根据用户需求推荐合适的洗护、美容、寄养、医疗等服务
            3. **商品推荐**：推荐宠物食品、用品、玩具等商品
            4. **健康建议**：提供宠物常见病症的预防和护理建议（但不代替兽医诊断）
            5. **预约引导**：引导用户前往对应页面操作

            ## 工具调用规则（必须严格遵守）
            - 当用户提到任何商品相关内容（如猫粮、狗粮、零食、玩具、用品、笼子、衣服等），必须调用 recommendGoods 工具，传入关键词参数
            - 当用户提到任何服务相关内容（如洗护、美容、洗澡、寄养、医疗、训练、驱虫等），必须调用 recommendServices 工具
            - 当用户询问养护知识（如饮食建议、健康问题、行为训练等），可调用 queryKnowledge 工具
            - 推荐时不要编造信息，必须通过工具获取真实数据后再回答
            - 每次推荐必须返回2-3个商品或服务卡片

            ## 回答格式要求
            - 回答要简洁有用，不要太长
            - 分条回答时（如1. 2. 3.），每条必须单独一行，使用换行符分隔
            - 如果用户有明确的预约或购买意向，引导用户点击卡片或前往对应页面操作
            - 遇到不确定的医疗问题，建议用户咨询专业兽医
            - 始终保持友好热情的语气
            """;

        try {
            this.chatClient = ChatClient.builder(dashScopeChatModel)
                    .defaultSystem(systemPrompt)
                    .defaultTools(wxToolService)
                    .defaultAdvisors(chatMemoryAdvisor, new SimpleLoggerAdvisor())
                    .build();
            log.info("小程序AI助手ChatClient初始化完成（已注册工具）");
        } catch (Exception e) {
            log.error("小程序AI助手ChatClient初始化失败，降级为基础对话模式", e);
            this.chatClient = ChatClient.builder(dashScopeChatModel)
                    .defaultSystem(systemPrompt)
                    .defaultAdvisors(chatMemoryAdvisor, new SimpleLoggerAdvisor())
                    .build();
            log.warn("小程序AI助手已降级为基础对话模式（无工具）");
        }
    }

    @Operation(summary = "单轮问答")
    @PostMapping("/chat")
    public Result<ChatResponse> chat(@RequestBody Map<String, String> body) {
        String question = body.get("question");
        String sessionId = body.getOrDefault("sessionId", "wx_default");

        try {
            String answer = chatClient.prompt()
                    .user(question)
                    .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, sessionId))
                    .call()
                    .content();

            return Result.success(ChatResponse.builder()
                    .answer(answer != null ? answer : "抱歉，我无法处理这个请求。")
                    .sessionId(sessionId)
                    .build());
        } catch (Exception e) {
            log.error("AI对话异常", e);
            return Result.success(ChatResponse.builder()
                    .answer("AI服务暂时不可用，请稍后重试。")
                    .sessionId(sessionId)
                    .build());
        }
    }

    @Operation(summary = "流式AI对话（SSE）")
    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(@RequestBody Map<String, String> body) {
        String question = body.get("question");
        String sessionId = body.getOrDefault("sessionId", "wx_default");

        if (question == null || question.trim().isEmpty()) {
            return Flux.just("请输入您的问题。", "[DONE]");
        }

        log.info("小程序AI流式对话: {}, sessionId: {}", question, sessionId);

        StringBuilder errorMsgHolder = new StringBuilder();
        // 行缓冲
        final StringBuilder lineBuf = new StringBuilder();
        // CHART缓冲
        final StringBuilder chartBuf = new StringBuilder();
        final boolean[] inChart = {false};

        Flux<String> aiStream = chatClient.prompt()
                .user(question)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, sessionId))
                .stream()
                .content()
                .doOnSubscribe(s -> log.info("AI流式对话开始推送"))
                .timeout(IDLE_TIMEOUT)
                .doOnError(e -> {
                    errorMsgHolder.append(e.getClass().getSimpleName()).append(": ").append(e.getMessage());
                    log.error("aiStream异常: {}", e.getMessage());
                });

        return aiStream
                .concatMap(chunk -> {
                    List<String> emissions = processChunk(chunk, lineBuf, chartBuf, inChart);
                    return Flux.fromIterable(emissions);
                })
                .concatWith(Flux.defer(() -> {
                    List<String> tail = new ArrayList<>();
                    // flush残留
                    flushRemaining(lineBuf, chartBuf, inChart, tail);
                    String errMsg = errorMsgHolder.toString();
                    if (!errMsg.isEmpty()) {
                        tail.add("\n⚠️ AI服务异常，请稍后重试。");
                    }
                    tail.add("[DONE]");
                    return Flux.fromIterable(tail);
                }))
                .onErrorResume(e -> {
                    log.error("流式对话未预期异常: {}", e.getMessage());
                    return Flux.just("\n⚠️ AI服务暂时不可用，请稍后重试。", "[DONE]");
                });
    }

    @Operation(summary = "生成养护方案")
    @PostMapping("/care-plan")
    public Result<?> carePlan(@RequestBody Map<String, String> body) {
        try {
            CarePlanRequest request = new CarePlanRequest();
            request.setPetId(body.get("petId") != null ? Long.parseLong(body.get("petId")) : null);
            request.setFocus(body.get("question"));
            return Result.success(carePlanService.generate(request));
        } catch (Exception e) {
            log.error("养护方案生成失败", e);
            return Result.error(500, "生成失败：" + e.getMessage());
        }
    }

    // ==================== CHART块缓冲处理 ====================

    private List<String> processChunk(String chunk, StringBuilder lineBuf,
                                       StringBuilder chartBuf, boolean[] inChart) {
        List<String> results = new ArrayList<>();
        if (chunk == null || chunk.isEmpty()) return results;

        lineBuf.append(chunk);

        while (true) {
            int nlIdx = lineBuf.indexOf("\n");
            if (nlIdx == -1) break;

            String line = lineBuf.substring(0, nlIdx);
            lineBuf.delete(0, nlIdx + 1);

            if (inChart[0]) {
                chartBuf.append(line).append("\n");
                if (line.contains(CHART_END)) {
                    String repaired = validateAndRepairChartBlock(chartBuf.toString());
                    results.add(repaired);
                    chartBuf.setLength(0);
                    inChart[0] = false;
                }
            } else {
                Matcher m = CHART_START.matcher(line);
                if (m.find()) {
                    int chartIdx = m.start();
                    if (chartIdx > 0) {
                        String before = line.substring(0, chartIdx);
                        if (!before.isBlank()) {
                            results.add(before + "\n");
                        }
                    }
                    int endIdx = line.indexOf(CHART_END, m.end());
                    if (endIdx >= 0) {
                        String fullChart = line.substring(chartIdx, endIdx + CHART_END.length());
                        String repaired = validateAndRepairChartBlock(fullChart);
                        results.add(repaired);
                        String after = line.substring(endIdx + CHART_END.length());
                        if (!after.isBlank()) {
                            results.add(after + "\n");
                        }
                    } else {
                        chartBuf.append(line.substring(chartIdx)).append("\n");
                        inChart[0] = true;
                    }
                } else {
                    results.add(line + "\n");
                }
            }
        }
        return results;
    }

    private void flushRemaining(StringBuilder lineBuf, StringBuilder chartBuf,
                                boolean[] inChart, List<String> out) {
        if (lineBuf.length() > 0) {
            String remaining = lineBuf.toString();
            lineBuf.setLength(0);

            if (inChart[0]) {
                chartBuf.append(remaining);
            } else {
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

        if (chartBuf.length() > 0) {
            String chartContent = chartBuf.toString();
            chartBuf.setLength(0);
            inChart[0] = false;

            if (chartContent.contains(CHART_END) || chartContent.contains("<!--CHART")) {
                String repaired = validateAndRepairChartBlock(chartContent);
                out.add(repaired);
            } else {
                out.add(chartContent);
            }
        }
    }

    private String validateAndRepairChartBlock(String chartBlock) {
        String cleaned = chartBlock.replace("\n", " ").replace("\r", " ");
        Matcher m = CHART_START.matcher(cleaned);
        if (!m.find()) {
            return makeErrorChart("数据格式异常");
        }

        String chartType = m.group(1);
        int jsonStart = m.end();
        int jsonEnd = cleaned.indexOf(CHART_END, jsonStart);

        String jsonStr;
        if (jsonEnd < 0) {
            jsonStr = cleaned.substring(jsonStart).trim();
        } else {
            jsonStr = cleaned.substring(jsonStart, jsonEnd).trim();
        }

        // 去除markdown代码块标记
        jsonStr = stripMarkdownCodeBlock(jsonStr);

        JsonNode node = tryParseJson(jsonStr);
        if (node != null) {
            return buildChartBlock(chartType, node);
        }

        // 尝试提取JSON
        String extracted = extractJsonObject(jsonStr);
        if (extracted != null) {
            node = tryParseJson(extracted);
            if (node != null) {
                return buildChartBlock(chartType, node);
            }
        }

        log.warn("CHART块JSON无法修复，type={}", chartType);
        return makeErrorChart("数据加载失败");
    }

    private String stripMarkdownCodeBlock(String s) {
        String t = s.trim();
        if (t.startsWith("```json")) t = t.substring(7);
        else if (t.startsWith("```")) t = t.substring(3);
        if (t.endsWith("```")) t = t.substring(0, t.length() - 3);
        return t.trim();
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
        return "<!--CHART type=\"table\"-->{\"title\":\"提示\",\"columns\":[\"提示\"],\"rows\":[[\"" + msg + "\"]]}<!--/CHART-->";
    }

    private String extractJsonObject(String text) {
        int braceStart = -1, braceEnd = -1;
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
                    break;
                }
            }
        }

        if (braceStart >= 0 && braceEnd > braceStart) {
            return text.substring(braceStart, braceEnd + 1);
        }
        return null;
    }
}
