package com.pet.lifespan.ai.dto;

import lombok.Data;

/**
 * 个性化养护方案请求
 */
@Data
public class CarePlanRequest {

    /** 宠物ID */
    private Long petId;

    /** 关注重点（可选）：DIET-饮食，CARE-护理，HEALTH-健康，EXERCISE-运动，ALL-综合 */
    private String focus;
}