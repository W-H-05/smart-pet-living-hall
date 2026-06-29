package com.pet.lifespan.ai.service;

import com.pet.lifespan.ai.dto.CarePlanRequest;
import com.pet.lifespan.ai.dto.CarePlanResponse;

/**
 * 个性化养护方案服务接口
 */
public interface CarePlanService {

    CarePlanResponse generate(CarePlanRequest request);
}