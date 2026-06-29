package com.pet.lifespan.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 会员返回VO
 */
@Data
public class MemberVO {

    private Long id;
    private String openid;
    private String nickname;
    private String realName;
    private String phone;
    private String avatar;
    private Integer gender;
    private LocalDate birthday;
    private String level;
    private Integer points;
    private BigDecimal balance;
    private BigDecimal totalConsumption;
    private String remark;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}