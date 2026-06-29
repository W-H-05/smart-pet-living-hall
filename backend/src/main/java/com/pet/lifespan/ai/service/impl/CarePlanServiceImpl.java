package com.pet.lifespan.ai.service.impl;

import com.pet.lifespan.ai.config.RagConfig;
import com.pet.lifespan.ai.dto.CarePlanRequest;
import com.pet.lifespan.ai.dto.CarePlanResponse;
import com.pet.lifespan.ai.dto.ChatResponse;
import com.pet.lifespan.ai.service.KnowledgeBaseService;
import com.pet.lifespan.ai.service.CarePlanService;
import com.pet.lifespan.common.BusinessException;
import com.pet.lifespan.common.ResultCode;
import com.pet.lifespan.entity.PetInfo;
import com.pet.lifespan.mapper.PetInfoMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.Period;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CarePlanServiceImpl implements CarePlanService {

    private final ChatModel chatModel;
    private final KnowledgeBaseService knowledgeBaseService;
    private final PetInfoMapper petInfoMapper;
    private final RagConfig ragConfig;

    private static final String CARE_PLAN_SYSTEM_PROMPT = """
            你是一位资深宠物养护专家，你需要根据宠物的基本信息，为宠物主人制定一份个性化的养护方案。
                        
            ## 重要限制（必须遵守）
            1. 你只能提供宠物养护、护理、喂养、行为训练等科普性质的咨询
            2. 严禁提供任何医疗诊断、处方建议、药物推荐或治疗方案
            3. 如果宠物有病史，可以提醒主人定期复查，但不要给出具体治疗建议
                        
            ## 输出格式要求
            请严格按照以下四个维度输出养护方案，每个维度用3-5条具体建议：
                        
            ### 饮食建议
            （根据宠物品种、年龄、体重，给出每日喂食量、适合的食物类型、禁忌食物等）
                        
            ### 护理建议
            （包括毛发护理、口腔护理、指甲修剪、洗澡频率等日常护理要点）
                        
            ### 健康注意事项
            （根据品种常见遗传病、年龄阶段多发病、宠物已有病史，提醒预防措施和定期检查）
                        
            ### 运动建议
            （根据品种运动需求、年龄阶段，给出每日运动量、适合的运动方式、注意事项）
                        
            ## 可参考的知识库内容：
            %s
            """;

    @Override
    public CarePlanResponse generate(CarePlanRequest request) {
        PetInfo pet = petInfoMapper.selectById(request.getPetId());
        if (pet == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "宠物不存在");
        }

        // 构建宠物档案描述
        String petProfile = buildPetProfile(pet, request.getFocus());

        // 语义检索相关知识
        String searchQuery = buildSearchQuery(pet, request.getFocus());
        List<Map<String, Object>> knowledgeItems = knowledgeBaseService.search(
                searchQuery, ragConfig.getTopK());
        String knowledgeContext = buildKnowledgeContext(knowledgeItems);

        // 组装提示词
        String systemPrompt = String.format(CARE_PLAN_SYSTEM_PROMPT, knowledgeContext);
        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(systemPrompt));
        messages.add(new UserMessage(petProfile));

        // 调用大模型
        String rawResponse = chatModel.call(new Prompt(messages)).getResult().getOutput().getText();

        // 解析结构化响应
        return parseResponse(rawResponse, pet, knowledgeItems);
    }

    private String buildPetProfile(PetInfo pet, String focus) {
        StringBuilder sb = new StringBuilder();
        sb.append("请为以下宠物制定养护方案：\n\n");
        sb.append("- 名字：").append(pet.getName()).append("\n");
        sb.append("- 物种：").append("DOG".equals(pet.getSpecies()) ? "狗" : "CAT".equals(pet.getSpecies()) ? "猫" : "其他").append("\n");
        if (StringUtils.hasText(pet.getBreed())) {
            sb.append("- 品种：").append(pet.getBreed()).append("\n");
        }
        if (pet.getBirthday() != null) {
            long months = ChronoUnit.MONTHS.between(pet.getBirthday(), LocalDate.now());
            sb.append("- 年龄：约").append(months).append("个月\n");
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

        if (StringUtils.hasText(focus)) {
            String focusLabel = switch (focus) {
                case "DIET" -> "饮食";
                case "CARE" -> "护理";
                case "HEALTH" -> "健康";
                case "EXERCISE" -> "运动";
                default -> "综合";
            };
            sb.append("\n特别关注：").append(focusLabel).append("方面");
        }

        return sb.toString();
    }

    private String buildSearchQuery(PetInfo pet, String focus) {
        StringBuilder sb = new StringBuilder();
        sb.append("DOG".equals(pet.getSpecies()) ? "狗" : "CAT".equals(pet.getSpecies()) ? "猫" : "宠物");
        if (StringUtils.hasText(pet.getBreed())) {
            sb.append(" ").append(pet.getBreed());
        }
        sb.append(" 养护 护理");
        if (StringUtils.hasText(focus)) {
            String focusLabel = switch (focus) {
                case "DIET" -> "饮食 喂养";
                case "CARE" -> "护理 洗护 美容";
                case "HEALTH" -> "健康 疾病预防";
                case "EXERCISE" -> "运动 遛狗";
                default -> "综合养护";
            };
            sb.append(" ").append(focusLabel);
        }
        return sb.toString();
    }

    private String buildKnowledgeContext(List<Map<String, Object>> items) {
        if (items.isEmpty()) {
            return "（暂无相关知识库内容，请基于通用宠物养护知识回答）";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            Map<String, Object> item = items.get(i);
            // 安全获取 source
            Object metadataObj = item.get("metadata");
            if (metadataObj instanceof Map<?, ?> metadata) {
                Object srcObj = metadata.get("source");
                if (srcObj instanceof String s && !s.isBlank()) {
                    sb.append("【来源：").append(s).append("】\n");
                }
            }
            Object contentObj = item.get("content");
            if (contentObj instanceof String s) {
                sb.append(s).append("\n\n");
            }
        }
        return sb.toString();
    }

    private CarePlanResponse parseResponse(String rawResponse, PetInfo pet,
                                           List<Map<String, Object>> knowledgeItems) {
        String dietAdvice = extractSection(rawResponse, "饮食建议");
        String careAdvice = extractSection(rawResponse, "护理建议");
        String healthNotes = extractSection(rawResponse, "健康注意事项");
        String exerciseAdvice = extractSection(rawResponse, "运动建议");

        return CarePlanResponse.builder()
                .petName(pet.getName())
                .breed(pet.getBreed())
                .title("【" + pet.getName() + "】专属养护方案")
                .content(rawResponse)
                .dietAdvice(dietAdvice)
                .careAdvice(careAdvice)
                .healthNotes(healthNotes)
                .exerciseAdvice(exerciseAdvice)
                .sources(buildSources(knowledgeItems))
                .build();
    }

    private String extractSection(String text, String sectionName) {
        String startMarker = "### " + sectionName;
        int start = text.indexOf(startMarker);
        if (start == -1) return "";
        start += startMarker.length();
        String remaining = text.substring(start);
        int end = remaining.indexOf("### ");
        if (end > 0) {
            remaining = remaining.substring(0, end);
        }
        return remaining.trim();
    }

    private List<ChatResponse.KnowledgeSource> buildSources(List<Map<String, Object>> items) {
        return items.stream().map(item -> {
            // 安全获取 source
            String source = null;
            Object metadataObj = item.get("metadata");
            if (metadataObj instanceof Map<?, ?> metadata) {
                Object srcObj = metadata.get("source");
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

            return ChatResponse.KnowledgeSource.builder()
                    .title(source != null ? source : "未知来源")
                    .content(content)
                    .build();
        }).collect(Collectors.toList());
    }
}