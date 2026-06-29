package com.pet.lifespan.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 商品新增/编辑DTO
 */
@Data
public class GoodsDTO {

    @NotBlank(message = "商品名称不能为空")
    private String name;

    private Long categoryId;
    private String categoryName;
    private String brand;

    @NotNull(message = "价格不能为空")
    private BigDecimal price;

    private BigDecimal originalPrice;

    @NotNull(message = "库存不能为空")
    private Integer stock;

    private String description;
    private String mainImage;
    private String detailImages;
    private String specifications;
    private Integer isRecommend;
    private Integer sortOrder;
}