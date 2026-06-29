package com.pet.lifespan.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.lifespan.dto.GoodsDTO;
import com.pet.lifespan.dto.GoodsQueryDTO;
import com.pet.lifespan.vo.GoodsVO;

public interface GoodsService {

    Page<GoodsVO> page(GoodsQueryDTO query);

    GoodsVO getById(Long id);

    GoodsVO create(GoodsDTO dto);

    GoodsVO update(Long id, GoodsDTO dto);

    void delete(Long id);

    void updateStatus(Long id, Integer status);
}