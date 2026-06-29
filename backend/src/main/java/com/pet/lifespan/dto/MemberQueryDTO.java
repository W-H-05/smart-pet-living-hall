package com.pet.lifespan.dto;

import lombok.Data;

/**
 * 会员查询DTO
 */
@Data
public class MemberQueryDTO {

    private String nickname;
    private String phone;
    private String level;
    private Integer status;

    private Integer page = 1;
    private Integer size = 10;
}