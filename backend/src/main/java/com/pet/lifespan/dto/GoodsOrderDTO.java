package com.pet.lifespan.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商品订单新增DTO
 */
@Data
public class GoodsOrderDTO {

    @NotNull(message = "会员ID不能为空")
    private Long memberId;

    private BigDecimal totalAmount;
    private BigDecimal actualAmount;
    private BigDecimal discountAmount;
    private String paymentMethod;
    private String deliveryAddress;
    private String deliveryName;
    private String deliveryPhone;
    private String remark;

    private List<OrderItem> items;

    @Data
    public static class OrderItem {
        @NotNull(message = "商品ID不能为空")
        private Long goodsId;
        @NotNull(message = "数量不能为空")
        private Integer quantity;
    }
}