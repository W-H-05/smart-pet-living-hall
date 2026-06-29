package com.pet.lifespan.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.lifespan.common.BusinessException;
import com.pet.lifespan.common.ResultCode;
import com.pet.lifespan.dto.PetInfoDTO;
import com.pet.lifespan.dto.PetInfoQueryDTO;
import com.pet.lifespan.entity.Member;
import com.pet.lifespan.entity.PetInfo;
import com.pet.lifespan.mapper.MemberMapper;
import com.pet.lifespan.mapper.PetInfoMapper;
import com.pet.lifespan.service.PetInfoService;
import com.pet.lifespan.vo.PetInfoVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PetInfoServiceImpl implements PetInfoService {

    private final PetInfoMapper petInfoMapper;
    private final MemberMapper memberMapper;

    @Override
    public Page<PetInfoVO> page(PetInfoQueryDTO query) {
        LambdaQueryWrapper<PetInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(query.getMemberId() != null, PetInfo::getMemberId, query.getMemberId());
        wrapper.like(StringUtils.hasText(query.getName()), PetInfo::getName, query.getName());
        wrapper.eq(StringUtils.hasText(query.getSpecies()), PetInfo::getSpecies, query.getSpecies());
        wrapper.eq(StringUtils.hasText(query.getBreed()), PetInfo::getBreed, query.getBreed());
        wrapper.eq(query.getGender() != null, PetInfo::getGender, query.getGender());
        wrapper.orderByDesc(PetInfo::getCreateTime);

        Page<PetInfo> page = petInfoMapper.selectPage(new Page<>(query.getPage(), query.getSize()), wrapper);

        List<Long> memberIds = page.getRecords().stream().map(PetInfo::getMemberId).distinct().toList();
        Map<Long, String> memberNameMap = memberIds.isEmpty() ? Map.of() : memberMapper.selectBatchIds(memberIds).stream()
                .collect(Collectors.toMap(Member::getId, m -> StringUtils.hasText(m.getRealName()) ? m.getRealName() : m.getNickname()));

        List<PetInfoVO> voList = page.getRecords().stream().map(entity -> {
            PetInfoVO vo = new PetInfoVO();
            BeanUtils.copyProperties(entity, vo);
            vo.setMemberName(memberNameMap.getOrDefault(entity.getMemberId(), ""));
            return vo;
        }).toList();

        Page<PetInfoVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public PetInfoVO getById(Long id) {
        PetInfo entity = petInfoMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "宠物档案不存在");
        }
        PetInfoVO vo = new PetInfoVO();
        BeanUtils.copyProperties(entity, vo);
        Member member = memberMapper.selectById(entity.getMemberId());
        if (member != null) {
            vo.setMemberName(StringUtils.hasText(member.getRealName()) ? member.getRealName() : member.getNickname());
        }
        return vo;
    }

    @Override
    public PetInfoVO create(PetInfoDTO dto) {
        PetInfo entity = new PetInfo();
        BeanUtils.copyProperties(dto, entity);
        entity.setStatus(1);
        petInfoMapper.insert(entity);
        return getById(entity.getId());
    }

    @Override
    public PetInfoVO update(Long id, PetInfoDTO dto) {
        PetInfo entity = petInfoMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "宠物档案不存在");
        }
        BeanUtils.copyProperties(dto, entity);
        entity.setId(id);
        petInfoMapper.updateById(entity);
        return getById(id);
    }

    @Override
    public void delete(Long id) {
        PetInfo entity = petInfoMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "宠物档案不存在");
        }
        petInfoMapper.deleteById(id);
    }
}