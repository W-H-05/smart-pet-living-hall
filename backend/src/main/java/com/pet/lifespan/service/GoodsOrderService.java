package com.pet.lifespan.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.lifespan.dto.GoodsOrderDTO;
import com.pet.lifespan.dto.GoodsOrderQueryDTO;
import com.pet.lifespan.vo.GoodsOrderVO;

public interface GoodsOrderService {

    Page<GoodsOrderVO> page(GoodsOrderQueryDTO query);

    GoodsOrderVO getById(Long id);

    GoodsOrderVO create(GoodsOrderDTO dto);

    void updateStatus(Long id, String status);

    void deliver(Long id, String expressCompany, String expressNo);

    void cancel(Long id, String reason);
}