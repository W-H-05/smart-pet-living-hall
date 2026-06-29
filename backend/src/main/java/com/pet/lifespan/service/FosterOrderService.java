package com.pet.lifespan.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.lifespan.dto.FosterOrderDTO;
import com.pet.lifespan.dto.FosterOrderQueryDTO;
import com.pet.lifespan.vo.FosterOrderVO;

public interface FosterOrderService {

    Page<FosterOrderVO> page(FosterOrderQueryDTO query);

    FosterOrderVO getById(Long id);

    FosterOrderVO create(FosterOrderDTO dto);

    void updateStatus(Long id, String status);

    void checkOut(Long id);

    void cancel(Long id, String reason);
}