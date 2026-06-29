package com.pet.lifespan.dto;

import lombok.Data;

/**
 * 寄养床位查询DTO
 */
@Data
public class FosterBedQueryDTO {

    private String bedNo;
    private String type;
    private String status;

    private Integer page = 1;
    private Integer size = 10;
}