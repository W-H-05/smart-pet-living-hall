package com.pet.lifespan.dto;

import lombok.Data;

/**
 * 商品查询DTO
 */
@Data
public class GoodsQueryDTO {

    private String keyword;
    private Long categoryId;
    private String brand;
    private Integer status;
    private Integer isRecommend;

    private Integer page = 1;
    private Integer size = 10;
}