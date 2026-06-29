package com.pet.lifespan.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.lifespan.common.Result;
import com.pet.lifespan.dto.PetInfoDTO;
import com.pet.lifespan.dto.PetInfoQueryDTO;
import com.pet.lifespan.service.PetInfoService;
import com.pet.lifespan.vo.PetInfoVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "宠物档案管理")
@RestController
@RequestMapping("/api/admin/pets")
@RequiredArgsConstructor
public class PetInfoController {

    private final PetInfoService petInfoService;

    @Operation(summary = "分页查询宠物档案")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Page<PetInfoVO>> page(PetInfoQueryDTO query) {
        return Result.success(petInfoService.page(query));
    }

    @Operation(summary = "根据ID查询宠物档案")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<PetInfoVO> getById(@PathVariable Long id) {
        return Result.success(petInfoService.getById(id));
    }

    @Operation(summary = "新增宠物档案")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<PetInfoVO> create(@Valid @RequestBody PetInfoDTO dto) {
        return Result.success(petInfoService.create(dto));
    }

    @Operation(summary = "更新宠物档案")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<PetInfoVO> update(@PathVariable Long id, @Valid @RequestBody PetInfoDTO dto) {
        return Result.success(petInfoService.update(id, dto));
    }

    @Operation(summary = "删除宠物档案")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> delete(@PathVariable Long id) {
        petInfoService.delete(id);
        return Result.success();
    }
}