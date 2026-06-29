package com.pet.lifespan.dto;

import lombok.Data;

/**
 * 商品订单查询DTO
 */
@Data
public class GoodsOrderQueryDTO {

    private String orderNo;
    private Long memberId;
    private String status;

    private Integer page = 1;
    private Integer size = 10;
}