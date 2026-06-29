package com.pet.lifespan.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.lifespan.common.Result;
import com.pet.lifespan.dto.GoodsDTO;
import com.pet.lifespan.dto.GoodsQueryDTO;
import com.pet.lifespan.service.GoodsService;
import com.pet.lifespan.vo.GoodsVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "宠物用品商城管理")
@RestController
@RequestMapping("/api/admin/goods")
@RequiredArgsConstructor
public class GoodsController {

    private final GoodsService goodsService;

    @Operation(summary = "分页查询商品")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Page<GoodsVO>> page(GoodsQueryDTO query) {
        return Result.success(goodsService.page(query));
    }

    @Operation(summary = "根据ID查询商品")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<GoodsVO> getById(@PathVariable Long id) {
        return Result.success(goodsService.getById(id));
    }

    @Operation(summary = "新增商品")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<GoodsVO> create(@Valid @RequestBody GoodsDTO dto) {
        return Result.success(goodsService.create(dto));
    }

    @Operation(summary = "更新商品")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<GoodsVO> update(@PathVariable Long id, @Valid @RequestBody GoodsDTO dto) {
        return Result.success(goodsService.update(id, dto));
    }

    @Operation(summary = "删除商品")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> delete(@PathVariable Long id) {
        goodsService.delete(id);
        return Result.success();
    }

    @Operation(summary = "上架/下架商品")
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        goodsService.updateStatus(id, status);
        return Result.success();
    }
}