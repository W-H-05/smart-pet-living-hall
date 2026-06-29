package com.pet.lifespan.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.lifespan.common.BusinessException;
import com.pet.lifespan.common.ResultCode;
import com.pet.lifespan.dto.FosterOrderDTO;
import com.pet.lifespan.dto.FosterOrderQueryDTO;
import com.pet.lifespan.entity.*;
import com.pet.lifespan.mapper.*;
import com.pet.lifespan.service.FosterOrderService;
import com.pet.lifespan.vo.FosterOrderVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FosterOrderServiceImpl implements FosterOrderService {

    private final FosterOrderMapper orderMapper;
    private final FosterBedMapper bedMapper;
    private final MemberMapper memberMapper;
    private final PetInfoMapper petInfoMapper;

    @Override
    public Page<FosterOrderVO> page(FosterOrderQueryDTO query) {
        LambdaQueryWrapper<FosterOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(query.getOrderNo()), FosterOrder::getOrderNo, query.getOrderNo());
        wrapper.eq(query.getMemberId() != null, FosterOrder::getMemberId, query.getMemberId());
        wrapper.eq(query.getBedId() != null, FosterOrder::getBedId, query.getBedId());
        wrapper.eq(StringUtils.hasText(query.getStatus()), FosterOrder::getStatus, query.getStatus());
        wrapper.orderByDesc(FosterOrder::getCreateTime);

        Page<FosterOrder> page = orderMapper.selectPage(new Page<>(query.getPage(), query.getSize()), wrapper);
        return convertPage(page);
    }

    @Override
    public FosterOrderVO getById(Long id) {
        FosterOrder entity = orderMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "订单不存在");
        }
        return enrichVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FosterOrderVO create(FosterOrderDTO dto) {
        // 检查床位状态
        FosterBed bed = bedMapper.selectById(dto.getBedId());
        if (bed == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "床位不存在");
        }
        if (!"IDLE".equals(bed.getStatus())) {
            throw new BusinessException(ResultCode.STATUS_ERROR, "该床位当前不可用");
        }

        long days = ChronoUnit.DAYS.between(dto.getCheckInTime(), dto.getCheckOutTime());
        if (days <= 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "退房时间必须晚于入住时间");
        }

        FosterOrder entity = new FosterOrder();
        BeanUtils.copyProperties(dto, entity);
        entity.setOrderNo(generateOrderNo("FS"));
        entity.setDays((int) days);
        entity.setPricePerDay(dto.getPricePerDay() != null ? dto.getPricePerDay() : bed.getPricePerDay());
        entity.setTotalAmount(dto.getTotalAmount() != null ? dto.getTotalAmount()
                : entity.getPricePerDay().multiply(new BigDecimal(days)));
        entity.setActualAmount(dto.getActualAmount() != null ? dto.getActualAmount() : entity.getTotalAmount());
        entity.setStatus("PENDING");
        orderMapper.insert(entity);
        return getById(entity.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, String status) {
        FosterOrder entity = orderMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "订单不存在");
        }
        entity.setStatus(status);
        if ("CHECKED_IN".equals(status)) {
            // 占用床位
            FosterBed bed = bedMapper.selectById(entity.getBedId());
            if (bed != null) {
                bed.setStatus("OCCUPIED");
                bedMapper.updateById(bed);
            }
        }
        orderMapper.updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkOut(Long id) {
        FosterOrder entity = orderMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "订单不存在");
        }
        if (!"CHECKED_IN".equals(entity.getStatus())) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR, "非入住状态不能退房");
        }
        entity.setStatus("CHECKED_OUT");
        entity.setActualCheckOutTime(LocalDateTime.now());
        entity.setPayTime(LocalDateTime.now());
        orderMapper.updateById(entity);

        // 释放床位
        FosterBed bed = bedMapper.selectById(entity.getBedId());
        if (bed != null) {
            bed.setStatus("IDLE");
            bedMapper.updateById(bed);
        }

        // 更新会员消费
        Member member = memberMapper.selectById(entity.getMemberId());
        if (member != null) {
            member.setTotalConsumption(member.getTotalConsumption().add(entity.getActualAmount()));
            memberMapper.updateById(member);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long id, String reason) {
        FosterOrder entity = orderMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "订单不存在");
        }
        if ("CHECKED_OUT".equals(entity.getStatus())) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR, "已退房的订单不能取消");
        }
        if ("CHECKED_IN".equals(entity.getStatus())) {
            // 释放床位
            FosterBed bed = bedMapper.selectById(entity.getBedId());
            if (bed != null) {
                bed.setStatus("IDLE");
                bedMapper.updateById(bed);
            }
        }
        entity.setStatus("CANCELLED");
        entity.setCancelReason(reason);
        orderMapper.updateById(entity);
    }

    private String generateOrderNo(String prefix) {
        return prefix + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", (int) (Math.random() * 10000));
    }

    private FosterOrderVO enrichVO(FosterOrder entity) {
        FosterOrderVO vo = new FosterOrderVO();
        BeanUtils.copyProperties(entity, vo);
        Member member = memberMapper.selectById(entity.getMemberId());
        if (member != null) {
            vo.setMemberName(StringUtils.hasText(member.getRealName()) ? member.getRealName() : member.getNickname());
        }
        PetInfo pet = petInfoMapper.selectById(entity.getPetId());
        if (pet != null) {
            vo.setPetName(pet.getName());
        }
        FosterBed bed = bedMapper.selectById(entity.getBedId());
        if (bed != null) {
            vo.setBedNo(bed.getBedNo());
        }
        return vo;
    }

    private Page<FosterOrderVO> convertPage(Page<FosterOrder> page) {
        List<Long> memberIds = page.getRecords().stream().map(FosterOrder::getMemberId).distinct().toList();
        Map<Long, String> memberNameMap = memberIds.isEmpty() ? Map.of() : memberMapper.selectBatchIds(memberIds).stream()
                .collect(Collectors.toMap(Member::getId, m -> StringUtils.hasText(m.getRealName()) ? m.getRealName() : m.getNickname()));

        List<Long> petIds = page.getRecords().stream().map(FosterOrder::getPetId).distinct().toList();
        Map<Long, String> petNameMap = petIds.isEmpty() ? Map.of() : petInfoMapper.selectBatchIds(petIds).stream()
                .collect(Collectors.toMap(PetInfo::getId, PetInfo::getName));

        List<Long> bedIds = page.getRecords().stream().map(FosterOrder::getBedId).distinct().toList();
        Map<Long, String> bedNoMap = bedIds.isEmpty() ? Map.of() : bedMapper.selectBatchIds(bedIds).stream()
                .collect(Collectors.toMap(FosterBed::getId, FosterBed::getBedNo));

        List<FosterOrderVO> voList = page.getRecords().stream().map(entity -> {
            FosterOrderVO vo = new FosterOrderVO();
            BeanUtils.copyProperties(entity, vo);
            vo.setMemberName(memberNameMap.getOrDefault(entity.getMemberId(), ""));
            vo.setPetName(petNameMap.getOrDefault(entity.getPetId(), ""));
            vo.setBedNo(bedNoMap.getOrDefault(entity.getBedId(), ""));
            return vo;
        }).toList();

        Page<FosterOrderVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(voList);
        return voPage;
    }
}