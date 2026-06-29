package com.pet.lifespan.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 服务订单新增/编辑DTO
 */
@Data
public class ServiceOrderDTO {

    @NotNull(message = "会员ID不能为空")
    private Long memberId;

    private Long petId;

    @NotNull(message = "服务项目ID不能为空")
    private Long serviceItemId;

    @NotNull(message = "预约时间不能为空")
    private LocalDateTime appointmentTime;

    private BigDecimal price;
    private BigDecimal actualAmount;
    private String paymentMethod;
    private String remark;
    private String contactName;
    private String contactPhone;
}