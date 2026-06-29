package com.pet.lifespan.dto;

import lombok.Data;

/**
 * 服务订单查询DTO
 */
@Data
public class ServiceOrderQueryDTO {

    private String orderNo;
    private Long memberId;
    private Long petId;
    private String category;
    private String status;

    private Integer page = 1;
    private Integer size = 10;
}