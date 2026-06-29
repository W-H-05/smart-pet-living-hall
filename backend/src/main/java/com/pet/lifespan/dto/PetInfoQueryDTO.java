package com.pet.lifespan.dto;

import lombok.Data;

/**
 * 宠物档案查询DTO
 */
@Data
public class PetInfoQueryDTO {

    private Long memberId;
    private String name;
    private String species;
    private String breed;
    private Integer gender;

    private Integer page = 1;
    private Integer size = 10;
}