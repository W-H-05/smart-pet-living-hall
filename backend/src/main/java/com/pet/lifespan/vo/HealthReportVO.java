package com.pet.lifespan.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 健康报告返回VO
 */
@Data
public class HealthReportVO {

    private Long id;
    private Long petId;
    private String petName;
    private Long memberId;
    private String memberName;
    private String reportType;
    private String title;
    private String content;
    private String fileUrl;
    private String doctorName;
    private LocalDate checkDate;
    private BigDecimal weight;
    private BigDecimal temperature;
    private String vitalSigns;
    private String diagnosis;
    private String suggestion;
    private LocalDate nextCheckDate;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}