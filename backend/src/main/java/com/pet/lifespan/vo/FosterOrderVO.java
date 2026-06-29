package com.pet.lifespan.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 寄养订单返回VO
 */
@Data
public class FosterOrderVO {

    private Long id;
    private String orderNo;
    private Long memberId;
    private String memberName;
    private Long petId;
    private String petName;
    private Long bedId;
    private String bedNo;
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
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}