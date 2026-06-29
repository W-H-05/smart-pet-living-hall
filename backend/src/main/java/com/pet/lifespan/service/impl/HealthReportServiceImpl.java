package com.pet.lifespan.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.lifespan.common.BusinessException;
import com.pet.lifespan.common.ResultCode;
import com.pet.lifespan.dto.HealthReportDTO;
import com.pet.lifespan.dto.HealthReportQueryDTO;
import com.pet.lifespan.entity.HealthReport;
import com.pet.lifespan.entity.Member;
import com.pet.lifespan.entity.PetInfo;
import com.pet.lifespan.mapper.HealthReportMapper;
import com.pet.lifespan.mapper.MemberMapper;
import com.pet.lifespan.mapper.PetInfoMapper;
import com.pet.lifespan.service.HealthReportService;
import com.pet.lifespan.vo.HealthReportVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HealthReportServiceImpl implements HealthReportService {

    private final HealthReportMapper reportMapper;
    private final PetInfoMapper petInfoMapper;
    private final MemberMapper memberMapper;

    @Override
    public Page<HealthReportVO> page(HealthReportQueryDTO query) {
        LambdaQueryWrapper<HealthReport> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(query.getPetId() != null, HealthReport::getPetId, query.getPetId());
        wrapper.eq(query.getMemberId() != null, HealthReport::getMemberId, query.getMemberId());
        wrapper.eq(StringUtils.hasText(query.getReportType()), HealthReport::getReportType, query.getReportType());
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w.like(HealthReport::getTitle, query.getKeyword())
                    .or().like(HealthReport::getDiagnosis, query.getKeyword()));
        }
        wrapper.orderByDesc(HealthReport::getCheckDate).orderByDesc(HealthReport::getCreateTime);

        Page<HealthReport> page = reportMapper.selectPage(new Page<>(query.getPage(), query.getSize()), wrapper);
        return convertPage(page);
    }

    @Override
    public HealthReportVO getById(Long id) {
        HealthReport entity = reportMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "健康报告不存在");
        }
        return enrichVO(entity);
    }

    @Override
    public HealthReportVO create(HealthReportDTO dto) {
        HealthReport entity = new HealthReport();
        BeanUtils.copyProperties(dto, entity);
        reportMapper.insert(entity);
        return getById(entity.getId());
    }

    @Override
    public HealthReportVO update(Long id, HealthReportDTO dto) {
        HealthReport entity = reportMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "健康报告不存在");
        }
        BeanUtils.copyProperties(dto, entity);
        entity.setId(id);
        reportMapper.updateById(entity);
        return getById(id);
    }

    @Override
    public void delete(Long id) {
        HealthReport entity = reportMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "健康报告不存在");
        }
        reportMapper.deleteById(id);
    }

    private HealthReportVO enrichVO(HealthReport entity) {
        HealthReportVO vo = new HealthReportVO();
        BeanUtils.copyProperties(entity, vo);
        PetInfo pet = petInfoMapper.selectById(entity.getPetId());
        if (pet != null) {
            vo.setPetName(pet.getName());
        }
        Member member = memberMapper.selectById(entity.getMemberId());
        if (member != null) {
            vo.setMemberName(StringUtils.hasText(member.getRealName()) ? member.getRealName() : member.getNickname());
        }
        return vo;
    }

    private Page<HealthReportVO> convertPage(Page<HealthReport> page) {
        List<Long> petIds = page.getRecords().stream().map(HealthReport::getPetId).distinct().toList();
        Map<Long, String> petNameMap = petIds.isEmpty() ? Map.of() : petInfoMapper.selectBatchIds(petIds).stream()
                .collect(Collectors.toMap(PetInfo::getId, PetInfo::getName));

        List<Long> memberIds = page.getRecords().stream().map(HealthReport::getMemberId).distinct().toList();
        Map<Long, String> memberNameMap = memberIds.isEmpty() ? Map.of() : memberMapper.selectBatchIds(memberIds).stream()
                .collect(Collectors.toMap(Member::getId, m -> StringUtils.hasText(m.getRealName()) ? m.getRealName() : m.getNickname()));

        List<HealthReportVO> voList = page.getRecords().stream().map(entity -> {
            HealthReportVO vo = new HealthReportVO();
            BeanUtils.copyProperties(entity, vo);
            vo.setPetName(petNameMap.getOrDefault(entity.getPetId(), ""));
            vo.setMemberName(memberNameMap.getOrDefault(entity.getMemberId(), ""));
            return vo;
        }).toList();

        Page<HealthReportVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(voList);
        return voPage;
    }
}