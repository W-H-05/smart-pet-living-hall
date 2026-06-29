package com.pet.lifespan.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 服务订单实体
 */
@Data
@TableName("service_order")
public class ServiceOrder {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNo;
    private Long memberId;
    private Long petId;
    private Long serviceItemId;
    private String serviceName;
    private String category;
    private LocalDateTime appointmentTime;
    private BigDecimal price;
    private BigDecimal actualAmount;
    private String paymentMethod;
    private String status;
    private String remark;
    private String cancelReason;
    private String contactName;
    private String contactPhone;
    private LocalDateTime payTime;
    private LocalDateTime completeTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}