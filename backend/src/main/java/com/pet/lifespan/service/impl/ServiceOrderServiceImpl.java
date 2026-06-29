package com.pet.lifespan.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.lifespan.common.BusinessException;
import com.pet.lifespan.common.ResultCode;
import com.pet.lifespan.dto.ServiceOrderDTO;
import com.pet.lifespan.dto.ServiceOrderQueryDTO;
import com.pet.lifespan.entity.Member;
import com.pet.lifespan.entity.PetInfo;
import com.pet.lifespan.entity.ServiceItem;
import com.pet.lifespan.entity.ServiceOrder;
import com.pet.lifespan.mapper.MemberMapper;
import com.pet.lifespan.mapper.PetInfoMapper;
import com.pet.lifespan.mapper.ServiceItemMapper;
import com.pet.lifespan.mapper.ServiceOrderMapper;
import com.pet.lifespan.service.ServiceOrderService;
import com.pet.lifespan.vo.ServiceOrderVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ServiceOrderServiceImpl implements ServiceOrderService {

    private final ServiceOrderMapper orderMapper;
    private final ServiceItemMapper serviceItemMapper;
    private final MemberMapper memberMapper;
    private final PetInfoMapper petInfoMapper;

    @Override
    public Page<ServiceOrderVO> page(ServiceOrderQueryDTO query) {
        LambdaQueryWrapper<ServiceOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(query.getOrderNo()), ServiceOrder::getOrderNo, query.getOrderNo());
        wrapper.eq(query.getMemberId() != null, ServiceOrder::getMemberId, query.getMemberId());
        wrapper.eq(query.getPetId() != null, ServiceOrder::getPetId, query.getPetId());
        wrapper.eq(StringUtils.hasText(query.getCategory()), ServiceOrder::getCategory, query.getCategory());
        wrapper.eq(StringUtils.hasText(query.getStatus()), ServiceOrder::getStatus, query.getStatus());
        wrapper.orderByDesc(ServiceOrder::getCreateTime);

        Page<ServiceOrder> page = orderMapper.selectPage(new Page<>(query.getPage(), query.getSize()), wrapper);
        return convertPage(page);
    }

    @Override
    public ServiceOrderVO getById(Long id) {
        ServiceOrder entity = orderMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "订单不存在");
        }
        return enrichVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ServiceOrderVO create(ServiceOrderDTO dto) {
        ServiceItem serviceItem = serviceItemMapper.selectById(dto.getServiceItemId());
        if (serviceItem == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "服务项目不存在");
        }
        if (serviceItem.getStatus() != 1) {
            throw new BusinessException(ResultCode.STATUS_ERROR, "该服务项目已下架");
        }

        ServiceOrder entity = new ServiceOrder();
        BeanUtils.copyProperties(dto, entity);
        entity.setOrderNo(generateOrderNo("SV"));
        entity.setServiceName(serviceItem.getName());
        entity.setCategory(serviceItem.getCategory());
        entity.setPrice(dto.getPrice() != null ? dto.getPrice() : serviceItem.getPrice());
        entity.setActualAmount(dto.getActualAmount() != null ? dto.getActualAmount() : entity.getPrice());
        entity.setStatus("PENDING");
        orderMapper.insert(entity);
        return getById(entity.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, String status) {
        ServiceOrder entity = orderMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "订单不存在");
        }
        entity.setStatus(status);
        if ("COMPLETED".equals(status)) {
            entity.setCompleteTime(LocalDateTime.now());
            entity.setPayTime(LocalDateTime.now());
            // 更新会员消费金额
            Member member = memberMapper.selectById(entity.getMemberId());
            if (member != null) {
                member.setTotalConsumption(member.getTotalConsumption().add(entity.getActualAmount()));
                memberMapper.updateById(member);
            }
        }
        orderMapper.updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long id, String reason) {
        ServiceOrder entity = orderMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "订单不存在");
        }
        if ("COMPLETED".equals(entity.getStatus())) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR, "已完成的订单不能取消");
        }
        entity.setStatus("CANCELLED");
        entity.setCancelReason(reason);
        orderMapper.updateById(entity);
    }

    private String generateOrderNo(String prefix) {
        return prefix + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", (int) (Math.random() * 10000));
    }

    private ServiceOrderVO enrichVO(ServiceOrder entity) {
        ServiceOrderVO vo = new ServiceOrderVO();
        BeanUtils.copyProperties(entity, vo);
        Member member = memberMapper.selectById(entity.getMemberId());
        if (member != null) {
            vo.setMemberName(StringUtils.hasText(member.getRealName()) ? member.getRealName() : member.getNickname());
        }
        if (entity.getPetId() != null) {
            PetInfo pet = petInfoMapper.selectById(entity.getPetId());
            if (pet != null) {
                vo.setPetName(pet.getName());
            }
        }
        return vo;
    }

    private Page<ServiceOrderVO> convertPage(Page<ServiceOrder> page) {
        List<Long> memberIds = page.getRecords().stream().map(ServiceOrder::getMemberId).filter(java.util.Objects::nonNull).distinct().toList();
        Map<Long, String> memberNameMap = memberIds.isEmpty() ? Map.of() : memberMapper.selectBatchIds(memberIds).stream()
                .collect(Collectors.toMap(Member::getId, m -> StringUtils.hasText(m.getRealName()) ? m.getRealName() : m.getNickname()));

        List<Long> petIds = page.getRecords().stream().map(ServiceOrder::getPetId).filter(java.util.Objects::nonNull).distinct().toList();
        Map<Long, String> petNameMap = petIds.isEmpty() ? Map.of() : petInfoMapper.selectBatchIds(petIds).stream()
                .collect(Collectors.toMap(PetInfo::getId, PetInfo::getName));

        List<ServiceOrderVO> voList = page.getRecords().stream().map(entity -> {
            ServiceOrderVO vo = new ServiceOrderVO();
            BeanUtils.copyProperties(entity, vo);
            vo.setMemberName(memberNameMap.getOrDefault(entity.getMemberId(), ""));
            vo.setPetName(petNameMap.getOrDefault(entity.getPetId(), ""));
            return vo;
        }).toList();

        Page<ServiceOrderVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(voList);
        return voPage;
    }
}