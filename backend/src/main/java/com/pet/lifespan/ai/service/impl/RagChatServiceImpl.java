package com.pet.lifespan.ai.service.impl;

import com.pet.lifespan.ai.config.RagConfig;
import com.pet.lifespan.ai.dto.ChatRequest;
import com.pet.lifespan.ai.dto.ChatResponse;
import com.pet.lifespan.ai.service.KnowledgeBaseService;
import com.pet.lifespan.ai.service.RagChatService;
import com.pet.lifespan.entity.PetInfo;
import com.pet.lifespan.mapper.PetInfoMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RagChatServiceImpl implements RagChatService {

    private final ChatModel chatModel;
    private final KnowledgeBaseService knowledgeBaseService;
    private final PetInfoMapper petInfoMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    private final RagConfig ragConfig;

    private static final String SESSION_KEY_PREFIX = "chat:session:";

    private static final String SYSTEM_PROMPT = """
            你是一位专业的宠物养护顾问，你的职责是为宠物主人提供科学、实用的宠物养护知识。
                        
            ## 重要限制（必须遵守）
            1. 你只能提供宠物养护、护理、喂养、行为训练等科普性质的咨询
            2. 严禁提供任何医疗诊断、处方建议、药物推荐或治疗方案
            3. 如果用户询问疾病诊断、用药、治疗等医疗问题，请明确告知"这属于兽医专业范畴，建议前往正规宠物医院就诊"
            4. 如果用户询问的内容与宠物养护无关，请礼貌引导回宠物养护话题
                        
            ## 回答要求
            - 回答应基于提供的知识库内容，结合你的专业知识
            - 如果知识库中没有相关信息，请诚实说明，不要编造
            - 回答要条理清晰、通俗易懂，适合宠物主人理解
            - 可在回答末尾加上温馨小贴士
                        
            ## 当前对话可参考的知识库内容：
            %s
            """;

    @Override
    public ChatResponse chat(ChatRequest request) {
        // 语义检索
        List<Map<String, Object>> knowledgeItems = knowledgeBaseService.search(
                request.getQuestion(), ragConfig.getTopK());

        // 提取知识内容
        String knowledgeContext = buildKnowledgeContext(knowledgeItems);

        // 构建宠物信息上下文
        String petContext = buildPetContext(request.getPetId());

        // 组装系统提示词
        String systemPrompt = String.format(SYSTEM_PROMPT, knowledgeContext);
        if (StringUtils.hasText(petContext)) {
            systemPrompt += "\n## 当前宠物信息：\n" + petContext;
        }

        // 构建消息列表
        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(systemPrompt));
        messages.add(new UserMessage(request.getQuestion()));

        // 调用大模型
        String answer = chatModel.call(new Prompt(messages)).getResult().getOutput().getText();

        // 构建响应
        return ChatResponse.builder()
                .answer(answer)
                .sources(buildSources(knowledgeItems))
                .build();
    }

    @Override
    @SuppressWarnings("unchecked")
    public ChatResponse chatWithSession(ChatRequest request) {
        String sessionId = request.getSessionId();
        if (!StringUtils.hasText(sessionId)) {
            sessionId = UUID.randomUUID().toString().replace("-", "");
        }

        // 语义检索
        List<Map<String, Object>> knowledgeItems = knowledgeBaseService.search(
                request.getQuestion(), ragConfig.getTopK());
        String knowledgeContext = buildKnowledgeContext(knowledgeItems);

        // 构建宠物信息上下文
        String petContext = buildPetContext(request.getPetId());

        // 组装系统提示词
        String systemPrompt = String.format(SYSTEM_PROMPT, knowledgeContext);
        if (StringUtils.hasText(petContext)) {
            systemPrompt += "\n## 当前宠物信息：\n" + petContext;
        }
        systemPrompt += "\n## 注意：这是多轮对话，请结合之前的对话历史理解用户的意图。";

        // 获取历史消息
        List<Map<String, String>> history = (List<Map<String, String>>) redisTemplate.opsForValue()
                .get(SESSION_KEY_PREFIX + sessionId);
        if (history == null) {
            history = new ArrayList<>();
        }

        // 构建消息列表
        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(systemPrompt));
        for (Map<String, String> msg : history) {
            if ("user".equals(msg.get("role"))) {
                messages.add(new UserMessage(msg.get("content")));
            } else if ("assistant".equals(msg.get("role"))) {
                messages.add(new AssistantMessage(msg.get("content")));
            }
        }
        messages.add(new UserMessage(request.getQuestion()));

        // 调用大模型
        String answer = chatModel.call(new Prompt(messages)).getResult().getOutput().getText();

        // 保存对话历史
        Map<String, String> userMsg = new HashMap<>();
        userMsg.put("role", "user");
        userMsg.put("content", request.getQuestion());
        history.add(userMsg);

        Map<String, String> assistantMsg = new HashMap<>();
        assistantMsg.put("role", "assistant");
        assistantMsg.put("content", answer);
        history.add(assistantMsg);

        // 限制历史长度，保留最近20轮
        if (history.size() > 40) {
            history = history.subList(history.size() - 40, history.size());
        }

        redisTemplate.opsForValue().set(SESSION_KEY_PREFIX + sessionId, history,
                ragConfig.getSessionTtl(), TimeUnit.SECONDS);

        return ChatResponse.builder()
                .sessionId(sessionId)
                .answer(answer)
                .sources(buildSources(knowledgeItems))
                .build();
    }

    private String buildKnowledgeContext(List<Map<String, Object>> items) {
        if (items.isEmpty()) {
            return "（暂无相关知识库内容，请基于通用宠物养护知识回答）";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            Map<String, Object> item = items.get(i);
            sb.append("【知识片段").append(i + 1).append("】");
            // 安全获取 source，防止 ClassCastException
            Object metadataObj = item.get("metadata");
            if (metadataObj instanceof Map<?, ?> metadata) {
                Object srcObj = metadata.get("source");
                if (srcObj instanceof String s && !s.isBlank()) {
                    sb.append(" 来源：").append(s);
                }
            }
            Object contentObj = item.get("content");
            if (contentObj instanceof String s) {
                sb.append("\n").append(s).append("\n\n");
            }
        }
        return sb.toString();
    }

    private String buildPetContext(Long petId) {
        if (petId == null) return "";
        PetInfo pet = petInfoMapper.selectById(petId);
        if (pet == null) return "";

        StringBuilder sb = new StringBuilder();
        sb.append("- 名字：").append(pet.getName()).append("\n");
        sb.append("- 物种：").append("DOG".equals(pet.getSpecies()) ? "狗" : "CAT".equals(pet.getSpecies()) ? "猫" : "其他").append("\n");
        if (StringUtils.hasText(pet.getBreed())) {
            sb.append("- 品种：").append(pet.getBreed()).append("\n");
        }
        if (pet.getBirthday() != null) {
            sb.append("- 出生日期：").append(pet.getBirthday()).append("\n");
        }
        if (pet.getWeight() != null) {
            sb.append("- 体重：").append(pet.getWeight()).append("kg\n");
        }
        if (pet.getGender() != null) {
            sb.append("- 性别：").append(pet.getGender() == 1 ? "公" : pet.getGender() == 2 ? "母" : "未知").append("\n");
        }
        if (pet.getIsSterilized() != null && pet.getIsSterilized() == 1) {
            sb.append("- 已绝育\n");
        }
        if (StringUtils.hasText(pet.getMedicalHistory())) {
            sb.append("- 病史：").append(pet.getMedicalHistory()).append("\n");
        }
        if (StringUtils.hasText(pet.getAllergies())) {
            sb.append("- 过敏史：").append(pet.getAllergies()).append("\n");
        }
        return sb.toString();
    }

    private List<ChatResponse.KnowledgeSource> buildSources(List<Map<String, Object>> items) {
        return items.stream().map(item -> {
            // 安全获取 source，防止 ClassCastException
            String source = null;
            Object metadataObj = item.get("metadata");
            if (metadataObj instanceof Map<?, ?>) {
                Object srcObj = ((Map<?, ?>) metadataObj).get("source");
                if (srcObj instanceof String s && !s.isBlank()) {
                    source = s;
                }
            }

            // 安全获取 content
            String content = null;
            Object contentObj = item.get("content");
            if (contentObj instanceof String s) {
                content = s;
                if (content.length() > 100) {
                    content = content.substring(0, 100) + "...";
                }
            }

            // 安全获取 similarity（可能是 Integer/Double/Float 等）
            Double similarity = null;
            Object simObj = item.get("similarity");
            if (simObj instanceof Number num) {
                similarity = num.doubleValue();
            }

            return ChatResponse.KnowledgeSource.builder()
                    .title(source != null ? source : "未知来源")
                    .content(content)
                    .similarity(similarity)
                    .build();
        }).collect(Collectors.toList());
    }
}