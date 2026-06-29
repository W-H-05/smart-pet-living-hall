package com.pet.lifespan.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 服务订单返回VO
 */
@Data
public class ServiceOrderVO {

    private Long id;
    private String orderNo;
    private Long memberId;
    private String memberName;
    private Long petId;
    private String petName;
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
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}