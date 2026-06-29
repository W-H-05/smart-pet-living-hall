package com.pet.lifespan.dto;

import lombok.Data;

/**
 * 健康报告查询DTO
 */
@Data
public class HealthReportQueryDTO {

    private Long petId;
    private Long memberId;
    private String reportType;
    private String keyword;

    private Integer page = 1;
    private Integer size = 10;
}