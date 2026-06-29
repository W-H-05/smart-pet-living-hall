package com.pet.lifespan.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 宠物档案返回VO
 */
@Data
public class PetInfoVO {

    private Long id;
    private Long memberId;
    private String memberName;
    private String name;
    private String species;
    private String breed;
    private Integer gender;
    private LocalDate birthday;
    private BigDecimal weight;
    private String color;
    private String photo;
    private Integer isSterilized;
    private String medicalHistory;
    private String allergies;
    private String chipId;
    private String remark;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}