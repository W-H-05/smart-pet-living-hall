package com.pet.lifespan.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.lifespan.common.Result;
import com.pet.lifespan.dto.MemberDTO;
import com.pet.lifespan.dto.MemberQueryDTO;
import com.pet.lifespan.service.MemberService;
import com.pet.lifespan.vo.MemberVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "会员管理")
@RestController
@RequestMapping("/api/admin/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    @Operation(summary = "分页查询会员")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Page<MemberVO>> page(MemberQueryDTO query) {
        return Result.success(memberService.page(query));
    }

    @Operation(summary = "根据ID查询会员")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<MemberVO> getById(@PathVariable Long id) {
        return Result.success(memberService.getById(id));
    }

    @Operation(summary = "新增会员")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<MemberVO> create(@Valid @RequestBody MemberDTO dto) {
        return Result.success(memberService.create(dto));
    }

    @Operation(summary = "更新会员信息")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<MemberVO> update(@PathVariable Long id, @Valid @RequestBody MemberDTO dto) {
        return Result.success(memberService.update(id, dto));
    }

    @Operation(summary = "删除会员")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> delete(@PathVariable Long id) {
        memberService.delete(id);
        return Result.success();
    }
}