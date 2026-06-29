package com.pet.lifespan.ai.controller;

import com.pet.lifespan.ai.dto.CarePlanRequest;
import com.pet.lifespan.ai.dto.CarePlanResponse;
import com.pet.lifespan.ai.dto.ChatRequest;
import com.pet.lifespan.ai.dto.ChatResponse;
import com.pet.lifespan.ai.service.CarePlanService;
import com.pet.lifespan.ai.service.RagChatService;
import com.pet.lifespan.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户端 - AI智能问答接口
 */
@Tag(name = "AI智能问答")
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiChatController {

    private final RagChatService ragChatService;
    private final CarePlanService carePlanService;

    @Operation(summary = "单轮问答")
    @PostMapping("/chat")
    public Result<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        return Result.success(ragChatService.chat(request));
    }

    @Operation(summary = "多轮对话")
    @PostMapping("/chat/session")
    public Result<ChatResponse> chatWithSession(@Valid @RequestBody ChatRequest request) {
        return Result.success(ragChatService.chatWithSession(request));
    }

    @Operation(summary = "生成个性化养护方案")
    @PostMapping("/care-plan")
    public Result<CarePlanResponse> generateCarePlan(@Valid @RequestBody CarePlanRequest request) {
        return Result.success(carePlanService.generate(request));
    }
}