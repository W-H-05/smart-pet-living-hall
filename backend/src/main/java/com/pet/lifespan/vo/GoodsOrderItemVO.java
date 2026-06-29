package com.pet.lifespan.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 商品订单明细VO
 */
@Data
public class GoodsOrderItemVO {

    private Long id;
    private Long orderId;
    private Long goodsId;
    private String goodsName;
    private String goodsImage;
    private BigDecimal price;
    private Integer quantity;
    private BigDecimal subtotal;
}