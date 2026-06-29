package com.pet.lifespan.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.lifespan.dto.ServiceOrderDTO;
import com.pet.lifespan.dto.ServiceOrderQueryDTO;
import com.pet.lifespan.vo.ServiceOrderVO;

public interface ServiceOrderService {

    Page<ServiceOrderVO> page(ServiceOrderQueryDTO query);

    ServiceOrderVO getById(Long id);

    ServiceOrderVO create(ServiceOrderDTO dto);

    void updateStatus(Long id, String status);

    void cancel(Long id, String reason);
}