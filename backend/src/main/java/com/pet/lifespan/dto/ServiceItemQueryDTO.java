package com.pet.lifespan.dto;

import lombok.Data;

/**
 * 服务项目查询DTO
 */
@Data
public class ServiceItemQueryDTO {

    private String name;
    private String category;
    private Integer status;

    private Integer page = 1;
    private Integer size = 10;
}