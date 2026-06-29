package com.pet.lifespan.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 会员新增/编辑DTO
 */
@Data
public class MemberDTO {

    private String openid;

    @NotBlank(message = "手机号不能为空")
    private String phone;

    private String nickname;
    private String realName;
    private String avatar;
    private Integer gender;
    private LocalDate birthday;
    private String level;
    private Integer points;
    private BigDecimal balance;
    private String remark;
}