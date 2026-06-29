package com.pet.lifespan.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 服务项目返回VO
 */
@Data
public class ServiceItemVO {

    private Long id;
    private String name;
    private String category;
    private String categoryName;
    private BigDecimal price;
    private Integer duration;
    private String description;
    private String image;
    private String notice;
    private Integer sortOrder;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}