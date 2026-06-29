package com.pet.lifespan.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 健康报告实体
 */
@Data
@TableName("health_report")
public class HealthReport {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long petId;
    private Long memberId;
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

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}