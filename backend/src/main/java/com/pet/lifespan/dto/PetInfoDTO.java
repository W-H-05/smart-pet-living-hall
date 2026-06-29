package com.pet.lifespan.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 宠物档案新增/编辑DTO
 */
@Data
public class PetInfoDTO {

    @NotNull(message = "会员ID不能为空")
    private Long memberId;

    @NotBlank(message = "宠物名称不能为空")
    private String name;

    @NotBlank(message = "物种不能为空")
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
}