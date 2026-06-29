package com.pet.lifespan.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.lifespan.dto.FosterBedDTO;
import com.pet.lifespan.dto.FosterBedQueryDTO;
import com.pet.lifespan.vo.FosterBedVO;

public interface FosterBedService {

    Page<FosterBedVO> page(FosterBedQueryDTO query);

    FosterBedVO getById(Long id);

    FosterBedVO create(FosterBedDTO dto);

    FosterBedVO update(Long id, FosterBedDTO dto);

    void delete(Long id);

    void updateStatus(Long id, String status);
}