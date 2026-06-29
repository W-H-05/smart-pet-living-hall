package com.pet.lifespan.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.lifespan.dto.ServiceItemDTO;
import com.pet.lifespan.dto.ServiceItemQueryDTO;
import com.pet.lifespan.vo.ServiceItemVO;

public interface ServiceItemService {

    Page<ServiceItemVO> page(ServiceItemQueryDTO query);

    ServiceItemVO getById(Long id);

    ServiceItemVO create(ServiceItemDTO dto);

    ServiceItemVO update(Long id, ServiceItemDTO dto);

    void delete(Long id);

    void updateStatus(Long id, Integer status);
}