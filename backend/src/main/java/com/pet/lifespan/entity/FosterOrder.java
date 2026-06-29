package com.pet.lifespan.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 寄养订单实体
 */
@Data
@TableName("foster_order")
public class FosterOrder {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNo;
    private Long memberId;
    private Long petId;
    private Long bedId;
    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime;
    private LocalDateTime actualCheckOutTime;
    private Integer days;
    private BigDecimal pricePerDay;
    private BigDecimal totalAmount;
    private BigDecimal actualAmount;
    private String paymentMethod;
    private String specialRequirements;
    private String status;
    private String remark;
    private String cancelReason;
    private LocalDateTime payTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}