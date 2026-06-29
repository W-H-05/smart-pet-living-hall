package com.pet.lifespan.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 会员实体
 */
@Data
@TableName("member")
public class Member {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String openid;
    private String unionid;
    private String nickname;
    private String realName;
    private String phone;
    private String password;
    private String avatar;
    private Integer gender;
    private LocalDate birthday;
    private String level;
    private Integer points;
    private BigDecimal balance;
    private BigDecimal totalConsumption;
    private String remark;
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}