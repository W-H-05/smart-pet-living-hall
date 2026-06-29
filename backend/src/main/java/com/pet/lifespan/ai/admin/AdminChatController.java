package com.pet.lifespan.ai.admin;

import com.pet.lifespan.ai.dto.ChatRequest;
import com.pet.lifespan.ai.dto.ChatResponse;
import com.pet.lifespan.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

/**
 * 管理端 - AI智能助手接口
 * 支持通过自然语言对话管理所有后台功能
 *
 * 权限校验设计（关键修复）：
 * 1. URL级别：SecurityConfig中 .requestMatchers("/api/admin/**").hasRole("ADMIN") 在Servlet过滤器链完成
 * 2. 方法级别：每个方法内部显式校验Authentication，在Flux创建前完成
 * 3. 不使用类级别 @PreAuthorize 注解：
 *    - 原因：@PreAuthorize 在类上创建CGLIB代理，对返回Flux的SSE方法，
 *      代理可能在响应式线程上重新触发安全检查，此时响应已提交（committed），
 *      ExceptionTranslationFilter无法处理403，导致"response already committed"错误
 *    - 替代方案：URL级+方法内显式检查，确保所有鉴权在SSE响应头提交前完成
 */
@Slf4j
@Tag(name = "管理端AI助手")
@RestController
@RequestMapping("/api/admin/ai")
@RequiredArgsConstructor
public class AdminChatController {

    private final AdminChatService adminChatService;

    @Operation(summary = "AI对话 - 通过自然语言管理后台")
    @PostMapping("/chat")
    public Result<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        // 显式权限校验：确保在业务逻辑执行前完成鉴权
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new org.springframework.security.access.AccessDeniedException("未登录或登录已过期");
        }
        log.info("管理端AI对话请求，用户: {}", auth.getName());
        return Result.success(adminChatService.chat(request));
    }

    @Operation(summary = "AI流式对话 - SSE实时推送，支持function calling")
    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(@Valid @RequestBody ChatRequest request) {
        // 显式权限校验：必须在流式传输开始前完成，确保未授权请求在流返回前被拦截
        // 此时响应尚未提交，如果权限不通过，Spring会正常返回HTTP 403
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new org.springframework.security.access.AccessDeniedException("未登录或登录已过期");
        }
        log.info("管理端AI流式对话请求，用户: {}", auth.getName());
        return adminChatService.chatStream(request.getQuestion(), request.getSessionId());
    }
}