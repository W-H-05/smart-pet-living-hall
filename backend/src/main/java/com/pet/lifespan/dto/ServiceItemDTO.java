package com.pet.lifespan.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 服务项目新增/编辑DTO
 */
@Data
public class ServiceItemDTO {

    @NotBlank(message = "服务名称不能为空")
    private String name;

    @NotBlank(message = "服务类别不能为空")
    private String category;

    @NotNull(message = "价格不能为空")
    private BigDecimal price;

    private Integer duration = 0;

    private String description;
    private String image;
    private String notice;
    private Integer sortOrder;
}