package com.pet.lifespan.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 健康报告新增/编辑DTO
 */
@Data
public class HealthReportDTO {

    @NotNull(message = "宠物ID不能为空")
    private Long petId;

    @NotNull(message = "会员ID不能为空")
    private Long memberId;

    @NotBlank(message = "报告类型不能为空")
    private String reportType;

    @NotBlank(message = "报告标题不能为空")
    private String title;

    private String content;
    private String fileUrl;
    private String doctorName;

    @NotNull(message = "检查日期不能为空")
    private LocalDate checkDate;

    private BigDecimal weight;
    private BigDecimal temperature;
    private String vitalSigns;
    private String diagnosis;
    private String suggestion;
    private LocalDate nextCheckDate;
    private String remark;
}