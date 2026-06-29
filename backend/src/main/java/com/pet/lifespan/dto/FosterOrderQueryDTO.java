package com.pet.lifespan.dto;

import lombok.Data;

/**
 * 寄养订单查询DTO
 */
@Data
public class FosterOrderQueryDTO {

    private String orderNo;
    private Long memberId;
    private Long bedId;
    private String status;

    private Integer page = 1;
    private Integer size = 10;
}