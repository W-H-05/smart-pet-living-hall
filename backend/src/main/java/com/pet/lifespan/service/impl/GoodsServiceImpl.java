package com.pet.lifespan.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.lifespan.common.BusinessException;
import com.pet.lifespan.common.ResultCode;
import com.pet.lifespan.dto.GoodsDTO;
import com.pet.lifespan.dto.GoodsQueryDTO;
import com.pet.lifespan.entity.Goods;
import com.pet.lifespan.mapper.GoodsMapper;
import com.pet.lifespan.service.GoodsService;
import com.pet.lifespan.vo.GoodsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GoodsServiceImpl implements GoodsService {

    private final GoodsMapper goodsMapper;

    @Override
    public Page<GoodsVO> page(GoodsQueryDTO query) {
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(query.getKeyword()), Goods::getName, query.getKeyword());
        wrapper.eq(query.getCategoryId() != null, Goods::getCategoryId, query.getCategoryId());
        wrapper.eq(StringUtils.hasText(query.getBrand()), Goods::getBrand, query.getBrand());
        wrapper.eq(query.getStatus() != null, Goods::getStatus, query.getStatus());
        wrapper.eq(query.getIsRecommend() != null, Goods::getIsRecommend, query.getIsRecommend());
        wrapper.orderByAsc(Goods::getSortOrder).orderByDesc(Goods::getCreateTime);

        Page<Goods> page = goodsMapper.selectPage(new Page<>(query.getPage(), query.getSize()), wrapper);
        List<GoodsVO> voList = page.getRecords().stream().map(entity -> {
            GoodsVO vo = new GoodsVO();
            BeanUtils.copyProperties(entity, vo);
            return vo;
        }).toList();

        Page<GoodsVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public GoodsVO getById(Long id) {
        Goods entity = goodsMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "商品不存在");
        }
        GoodsVO vo = new GoodsVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    @Override
    public GoodsVO create(GoodsDTO dto) {
        Goods entity = new Goods();
        BeanUtils.copyProperties(dto, entity);
        entity.setStatus(1);
        entity.setSales(0);
        goodsMapper.insert(entity);
        return getById(entity.getId());
    }

    @Override
    public GoodsVO update(Long id, GoodsDTO dto) {
        Goods entity = goodsMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "商品不存在");
        }
        BeanUtils.copyProperties(dto, entity);
        entity.setId(id);
        goodsMapper.updateById(entity);
        return getById(id);
    }

    @Override
    public void delete(Long id) {
        Goods entity = goodsMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "商品不存在");
        }
        goodsMapper.deleteById(id);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        Goods entity = goodsMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "商品不存在");
        }
        entity.setStatus(status);
        goodsMapper.updateById(entity);
    }
}