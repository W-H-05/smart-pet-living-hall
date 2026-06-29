package com.pet.lifespan.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 寄养床位返回VO
 */
@Data
public class FosterBedVO {

    private Long id;
    private String bedNo;
    private String name;
    private String type;
    private BigDecimal pricePerDay;
    private String sizeDesc;
    private String facilities;
    private String status;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}