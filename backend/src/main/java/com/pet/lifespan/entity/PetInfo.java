package com.pet.lifespan.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 宠物档案实体
 */
@Data
@TableName("pet_info")
public class PetInfo {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long memberId;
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

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}