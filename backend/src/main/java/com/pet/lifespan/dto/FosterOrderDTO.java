package com.pet.lifespan.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 寄养订单新增/编辑DTO
 */
@Data
public class FosterOrderDTO {

    @NotNull(message = "会员ID不能为空")
    private Long memberId;

    @NotNull(message = "宠物ID不能为空")
    private Long petId;

    @NotNull(message = "床位ID不能为空")
    private Long bedId;

    @NotNull(message = "入住时间不能为空")
    private LocalDateTime checkInTime;

    @NotNull(message = "预计退房时间不能为空")
    private LocalDateTime checkOutTime;

    private BigDecimal pricePerDay;
    private BigDecimal totalAmount;
    private BigDecimal actualAmount;
    private String paymentMethod;
    private String specialRequirements;
    private String remark;
}