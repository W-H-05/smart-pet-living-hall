package com.pet.lifespan.common;

import lombok.Getter;

/**
 * 统一状态码枚举
 */
@Getter
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    ERROR(500, "服务器内部错误"),

    // 参数校验
    PARAM_ERROR(400, "参数错误"),
    PARAM_VALIDATE_FAIL(4001, "参数校验失败"),

    // 认证授权
    UNAUTHORIZED(401, "未登录或Token已过期"),
    FORBIDDEN(403, "无权限访问"),
    TOKEN_INVALID(4011, "Token无效"),
    TOKEN_EXPIRED(4012, "Token已过期"),

    // 用户相关
    USER_NOT_FOUND(1001, "用户不存在"),
    USERNAME_EXIST(1002, "用户名已存在"),
    PASSWORD_ERROR(1003, "密码错误"),
    ACCOUNT_DISABLED(1004, "账号已被禁用"),

    // 业务相关
    BUSINESS_ERROR(3001, "业务处理异常"),
    DATA_NOT_FOUND(3002, "数据不存在"),
    DATA_EXIST(3003, "数据已存在"),
    OPERATION_FAILED(3004, "操作失败"),
    STATUS_ERROR(3005, "状态异常"),

    // 订单相关
    ORDER_NOT_FOUND(4001, "订单不存在"),
    ORDER_STATUS_ERROR(4002, "订单状态不允许此操作"),
    ORDER_CANCEL_FAILED(4003, "订单取消失败"),

    // 文件相关
    FILE_UPLOAD_FAILED(5001, "文件上传失败"),
    FILE_NOT_FOUND(5002, "文件不存在"),
    FILE_TYPE_NOT_SUPPORT(5003, "不支持的文件类型"),
    FILE_SIZE_EXCEED(5004, "文件大小超出限制"),

    // AI相关
    AI_SERVICE_ERROR(6001, "AI服务异常"),
    AI_KNOWLEDGE_ERROR(6002, "知识库处理异常");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}