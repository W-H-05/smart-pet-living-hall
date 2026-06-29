package com.pet.lifespan.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 商品订单返回VO
 */
@Data
public class GoodsOrderVO {

    private Long id;
    private String orderNo;
    private Long memberId;
    private String memberName;
    private BigDecimal totalAmount;
    private BigDecimal actualAmount;
    private BigDecimal discountAmount;
    private String paymentMethod;
    private String deliveryAddress;
    private String deliveryName;
    private String deliveryPhone;
    private String expressCompany;
    private String expressNo;
    private String status;
    private String remark;
    private String cancelReason;
    private LocalDateTime payTime;
    private LocalDateTime deliverTime;
    private LocalDateTime receiveTime;
    private LocalDateTime completeTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private List<GoodsOrderItemVO> items;
}