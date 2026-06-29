package com.pet.lifespan.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.lifespan.common.BusinessException;
import com.pet.lifespan.common.ResultCode;
import com.pet.lifespan.dto.ServiceItemDTO;
import com.pet.lifespan.dto.ServiceItemQueryDTO;
import com.pet.lifespan.entity.ServiceItem;
import com.pet.lifespan.mapper.ServiceItemMapper;
import com.pet.lifespan.service.ServiceItemService;
import com.pet.lifespan.vo.ServiceItemVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ServiceItemServiceImpl implements ServiceItemService {

    private final ServiceItemMapper serviceItemMapper;

    @Override
    public Page<ServiceItemVO> page(ServiceItemQueryDTO query) {
        LambdaQueryWrapper<ServiceItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(query.getName()), ServiceItem::getName, query.getName());
        wrapper.eq(StringUtils.hasText(query.getCategory()), ServiceItem::getCategory, query.getCategory());
        wrapper.eq(query.getStatus() != null, ServiceItem::getStatus, query.getStatus());
        wrapper.orderByAsc(ServiceItem::getSortOrder).orderByDesc(ServiceItem::getCreateTime);

        Page<ServiceItem> page = serviceItemMapper.selectPage(new Page<>(query.getPage(), query.getSize()), wrapper);
        List<ServiceItemVO> voList = page.getRecords().stream().map(entity -> {
            ServiceItemVO vo = new ServiceItemVO();
            BeanUtils.copyProperties(entity, vo);
            return vo;
        }).toList();

        Page<ServiceItemVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public ServiceItemVO getById(Long id) {
        ServiceItem entity = serviceItemMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "服务项目不存在");
        }
        ServiceItemVO vo = new ServiceItemVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    @Override
    public ServiceItemVO create(ServiceItemDTO dto) {
        ServiceItem entity = new ServiceItem();
        BeanUtils.copyProperties(dto, entity);
        entity.setStatus(1);
        serviceItemMapper.insert(entity);
        return getById(entity.getId());
    }

    @Override
    public ServiceItemVO update(Long id, ServiceItemDTO dto) {
        ServiceItem entity = serviceItemMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "服务项目不存在");
        }
        BeanUtils.copyProperties(dto, entity);
        entity.setId(id);
        serviceItemMapper.updateById(entity);
        return getById(id);
    }

    @Override
    public void delete(Long id) {
        ServiceItem entity = serviceItemMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "服务项目不存在");
        }
        serviceItemMapper.deleteById(id);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        ServiceItem entity = serviceItemMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "服务项目不存在");
        }
        entity.setStatus(status);
        serviceItemMapper.updateById(entity);
    }
}