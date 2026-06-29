package com.pet.lifespan.controller.wx;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pet.lifespan.common.Result;
import com.pet.lifespan.dto.FileUploadResult;
import com.pet.lifespan.entity.Member;
import com.pet.lifespan.mapper.MemberMapper;
import com.pet.lifespan.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 小程序端 - 会员接口
 */
@Tag(name = "小程序-会员")
@RestController
@RequestMapping("/api/wx/member")
@RequiredArgsConstructor
public class WxMemberController {

    private final MemberMapper memberMapper;
    private final FileService fileService;

    @Operation(summary = "手机号登录/注册")
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String phone = body.get("phone");
        String password = body.getOrDefault("password", "");

        if (phone == null || phone.trim().isEmpty()) {
            return Result.error(400, "手机号不能为空");
        }
        // 密码默认等于手机号
        if (password.isEmpty()) {
            password = phone;
        }

        // 根据手机号查找会员
        Member member = memberMapper.selectOne(
                new LambdaQueryWrapper<Member>().eq(Member::getPhone, phone));

        if (member == null) {
            // 新用户注册，密码默认等于手机号
            member = new Member();
            member.setPhone(phone);
            member.setPassword(password);
            member.setNickname("用户" + phone.substring(phone.length() - 4));
            member.setLevel("普通会员");
            member.setPoints(0);
            member.setBalance(java.math.BigDecimal.ZERO);
            member.setTotalConsumption(java.math.BigDecimal.ZERO);
            member.setStatus(1);
            member.setCreateTime(LocalDateTime.now());
            member.setUpdateTime(LocalDateTime.now());
            memberMapper.insert(member);
        } else {
            // 验证密码
            if (member.getPassword() == null) {
                // 老用户没有密码，设置默认密码
                member.setPassword(password);
            }
            if (!password.equals(member.getPassword())) {
                return Result.error(401, "密码错误");
            }
            member.setUpdateTime(LocalDateTime.now());
            memberMapper.updateById(member);
        }

        // 生成简易token
        String token = UUID.randomUUID().toString().replace("-", "");

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("memberId", member.getId());
        data.put("nickname", member.getNickname());
        data.put("avatar", member.getAvatar());
        data.put("phone", member.getPhone());
        data.put("gender", member.getGender());
        data.put("level", member.getLevel());
        data.put("points", member.getPoints());
        data.put("balance", member.getBalance());
        data.put("totalConsumption", member.getTotalConsumption());
        return Result.success(data);
    }

    @Operation(summary = "获取会员信息")
    @GetMapping("/{id}")
    public Result<Map<String, Object>> profile(@PathVariable Long id) {
        Member member = memberMapper.selectById(id);
        if (member == null) {
            return Result.error(404, "会员不存在");
        }
        Map<String, Object> data = new HashMap<>();
        data.put("memberId", member.getId());
        data.put("nickname", member.getNickname());
        data.put("avatar", member.getAvatar());
        data.put("phone", member.getPhone());
        data.put("gender", member.getGender());
        data.put("level", member.getLevel());
        data.put("points", member.getPoints());
        data.put("balance", member.getBalance());
        data.put("totalConsumption", member.getTotalConsumption());
        return Result.success(data);
    }

    @Operation(summary = "更新会员信息")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Member member = memberMapper.selectById(id);
        if (member == null) {
            return Result.error(404, "会员不存在");
        }
        if (body.containsKey("nickname")) {
            Object nickname = body.get("nickname");
            if (nickname != null) member.setNickname(String.valueOf(nickname));
        }
        if (body.containsKey("avatar")) {
            Object avatar = body.get("avatar");
            if (avatar != null) member.setAvatar(String.valueOf(avatar));
        }
        if (body.containsKey("phone")) {
            Object phone = body.get("phone");
            if (phone != null) member.setPhone(String.valueOf(phone));
        }
        if (body.containsKey("gender")) {
            Object gender = body.get("gender");
            if (gender != null && !"".equals(gender)) {
                try {
                    member.setGender(Integer.valueOf(String.valueOf(gender)));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        member.setUpdateTime(LocalDateTime.now());
        memberMapper.updateById(member);
        return Result.success();
    }

    @Operation(summary = "上传会员头像")
    @PostMapping("/{id}/avatar")
    public Result<Map<String, String>> uploadAvatar(@PathVariable Long id,
                                                     @RequestParam("file") MultipartFile file) {
        Member member = memberMapper.selectById(id);
        if (member == null) {
            return Result.error(404, "会员不存在");
        }
        FileUploadResult uploaded = fileService.upload(file, "avatar");
        member.setAvatar(uploaded.getAccessUrl());
        member.setUpdateTime(LocalDateTime.now());
        memberMapper.updateById(member);

        Map<String, String> data = new HashMap<>();
        data.put("avatar", uploaded.getAccessUrl());
        return Result.success(data);
    }
}