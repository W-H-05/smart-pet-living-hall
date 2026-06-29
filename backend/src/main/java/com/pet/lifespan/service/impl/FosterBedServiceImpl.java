package com.pet.lifespan.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.lifespan.common.BusinessException;
import com.pet.lifespan.common.ResultCode;
import com.pet.lifespan.dto.FosterBedDTO;
import com.pet.lifespan.dto.FosterBedQueryDTO;
import com.pet.lifespan.entity.FosterBed;
import com.pet.lifespan.mapper.FosterBedMapper;
import com.pet.lifespan.service.FosterBedService;
import com.pet.lifespan.vo.FosterBedVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FosterBedServiceImpl implements FosterBedService {

    private final FosterBedMapper fosterBedMapper;

    @Override
    public Page<FosterBedVO> page(FosterBedQueryDTO query) {
        LambdaQueryWrapper<FosterBed> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(query.getBedNo()), FosterBed::getBedNo, query.getBedNo());
        wrapper.eq(StringUtils.hasText(query.getType()), FosterBed::getType, query.getType());
        wrapper.eq(StringUtils.hasText(query.getStatus()), FosterBed::getStatus, query.getStatus());
        wrapper.orderByAsc(FosterBed::getBedNo);

        Page<FosterBed> page = fosterBedMapper.selectPage(new Page<>(query.getPage(), query.getSize()), wrapper);
        return convertPage(page);
    }

    @Override
    public FosterBedVO getById(Long id) {
        FosterBed entity = fosterBedMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "床位不存在");
        }
        return convertToVO(entity);
    }

    @Override
    public FosterBedVO create(FosterBedDTO dto) {
        // 检查编号唯一性
        LambdaQueryWrapper<FosterBed> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FosterBed::getBedNo, dto.getBedNo());
        if (fosterBedMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(ResultCode.DATA_EXIST, "床位编号已存在");
        }
        FosterBed entity = new FosterBed();
        BeanUtils.copyProperties(dto, entity);
        entity.setStatus("IDLE");
        fosterBedMapper.insert(entity);
        return getById(entity.getId());
    }

    @Override
    public FosterBedVO update(Long id, FosterBedDTO dto) {
        FosterBed entity = fosterBedMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "床位不存在");
        }
        // 检查编号唯一性
        if (!entity.getBedNo().equals(dto.getBedNo())) {
            LambdaQueryWrapper<FosterBed> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(FosterBed::getBedNo, dto.getBedNo());
            if (fosterBedMapper.selectCount(wrapper) > 0) {
                throw new BusinessException(ResultCode.DATA_EXIST, "床位编号已存在");
            }
        }
        BeanUtils.copyProperties(dto, entity);
        entity.setId(id);
        fosterBedMapper.updateById(entity);
        return getById(id);
    }

    @Override
    public void delete(Long id) {
        FosterBed entity = fosterBedMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "床位不存在");
        }
        if ("OCCUPIED".equals(entity.getStatus())) {
            throw new BusinessException(ResultCode.STATUS_ERROR, "占用的床位不能删除");
        }
        fosterBedMapper.deleteById(id);
    }

    @Override
    public void updateStatus(Long id, String status) {
        FosterBed entity = fosterBedMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "床位不存在");
        }
        entity.setStatus(status);
        fosterBedMapper.updateById(entity);
    }

    private FosterBedVO convertToVO(FosterBed entity) {
        FosterBedVO vo = new FosterBedVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    private Page<FosterBedVO> convertPage(Page<FosterBed> page) {
        List<FosterBedVO> voList = page.getRecords().stream().map(this::convertToVO).toList();
        Page<FosterBedVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(voList);
        return voPage;
    }
}