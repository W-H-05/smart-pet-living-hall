package com.pet.lifespan.controller.wx;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.lifespan.common.Result;
import com.pet.lifespan.entity.Goods;
import com.pet.lifespan.mapper.GoodsMapper;
import com.pet.lifespan.vo.GoodsVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 小程序端 - 商品接口
 */
@Tag(name = "小程序-商品")
@RestController
@RequestMapping("/api/wx/goods")
@RequiredArgsConstructor
public class WxGoodsController {

    private final GoodsMapper goodsMapper;

    @Operation(summary = "获取商品列表")
    @GetMapping
    public Result<Page<GoodsVO>> list(
            @RequestParam(required = false) String categoryName,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Goods::getStatus, 1);
        if (categoryName != null && !categoryName.isEmpty()) {
            wrapper.eq(Goods::getCategoryName, categoryName);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Goods::getName, keyword);
        }
        wrapper.orderByDesc(Goods::getIsRecommend).orderByAsc(Goods::getSortOrder);

        Page<Goods> entityPage = new Page<>(page, size);
        Page<Goods> result = goodsMapper.selectPage(entityPage, wrapper);

        Page<GoodsVO> voPage = new Page<>(page, size, result.getTotal());
        List<GoodsVO> voList = result.getRecords().stream().map(e -> {
            GoodsVO vo = new GoodsVO();
            BeanUtils.copyProperties(e, vo);
            vo.setMainImage(e.getMainImage());
            return vo;
        }).collect(Collectors.toList());
        voPage.setRecords(voList);
        return Result.success(voPage);
    }

    @Operation(summary = "获取商品分类列表")
    @GetMapping("/categories")
    public Result<List<String>> categories() {
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Goods::getStatus, 1);
        wrapper.select(Goods::getCategoryName);
        wrapper.groupBy(Goods::getCategoryName);
        List<Goods> list = goodsMapper.selectList(wrapper);
        List<String> categories = list.stream().map(Goods::getCategoryName).collect(Collectors.toList());
        return Result.success(categories);
    }

    @Operation(summary = "获取商品详情")
    @GetMapping("/{id}")
    public Result<GoodsVO> detail(@PathVariable Long id) {
        Goods entity = goodsMapper.selectById(id);
        if (entity == null) {
            return Result.error(404, "商品不存在");
        }
        GoodsVO vo = new GoodsVO();
        BeanUtils.copyProperties(entity, vo);
        vo.setMainImage(entity.getMainImage());
        return Result.success(vo);
    }

    @Operation(summary = "搜索商品")
    @GetMapping("/search")
    public Result<Page<GoodsVO>> search(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        return list(null, keyword, page, size);
    }
}