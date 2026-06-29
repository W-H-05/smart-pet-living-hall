package com.pet.lifespan.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 个性化养护方案响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CarePlanResponse {

    /** 宠物名称 */
    private String petName;

    /** 品种 */
    private String breed;

    /** 养护方案标题 */
    private String title;

    /** 养护方案内容（结构化） */
    private String content;

    /** 饮食建议 */
    private String dietAdvice;

    /** 护理建议 */
    private String careAdvice;

    /** 健康注意事项 */
    private String healthNotes;

    /** 运动建议 */
    private String exerciseAdvice;

    /** 参考的知识来源 */
    private List<ChatResponse.KnowledgeSource> sources;
}