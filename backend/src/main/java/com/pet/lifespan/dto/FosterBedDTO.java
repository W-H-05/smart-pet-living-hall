package com.pet.lifespan.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 寄养床位新增/编辑DTO
 */
@Data
public class FosterBedDTO {

    @NotBlank(message = "床位编号不能为空")
    private String bedNo;

    private String name;

    @NotBlank(message = "床位类型不能为空")
    private String type;

    @NotNull(message = "每日价格不能为空")
    private BigDecimal pricePerDay;

    private String sizeDesc;
    private String facilities;
    private String remark;
}