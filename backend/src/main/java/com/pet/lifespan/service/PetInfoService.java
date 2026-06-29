package com.pet.lifespan.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.lifespan.dto.PetInfoDTO;
import com.pet.lifespan.dto.PetInfoQueryDTO;
import com.pet.lifespan.vo.PetInfoVO;

/**
 * 宠物档案服务接口
 */
public interface PetInfoService {

    Page<PetInfoVO> page(PetInfoQueryDTO query);

    PetInfoVO getById(Long id);

    PetInfoVO create(PetInfoDTO dto);

    PetInfoVO update(Long id, PetInfoDTO dto);

    void delete(Long id);
}