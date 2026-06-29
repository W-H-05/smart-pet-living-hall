package com.pet.lifespan.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 寄养床位实体
 */
@Data
@TableName("foster_bed")
public class FosterBed {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String bedNo;
    private String name;
    private String type;
    private BigDecimal pricePerDay;
    private String sizeDesc;
    private String facilities;
    private String status;
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}