package com.pet.lifespan.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.lifespan.common.BusinessException;
import com.pet.lifespan.common.ResultCode;
import com.pet.lifespan.dto.MemberDTO;
import com.pet.lifespan.dto.MemberQueryDTO;
import com.pet.lifespan.entity.Member;
import com.pet.lifespan.mapper.MemberMapper;
import com.pet.lifespan.service.MemberService;
import com.pet.lifespan.vo.MemberVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MemberServiceImpl implements MemberService {

    private final MemberMapper memberMapper;

    @Override
    public Page<MemberVO> page(MemberQueryDTO query) {
        LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(query.getNickname()), Member::getNickname, query.getNickname());
        wrapper.like(StringUtils.hasText(query.getPhone()), Member::getPhone, query.getPhone());
        wrapper.eq(StringUtils.hasText(query.getLevel()), Member::getLevel, query.getLevel());
        wrapper.eq(query.getStatus() != null, Member::getStatus, query.getStatus());
        wrapper.orderByDesc(Member::getCreateTime);

        Page<Member> page = memberMapper.selectPage(new Page<>(query.getPage(), query.getSize()), wrapper);

        List<MemberVO> voList = page.getRecords().stream().map(entity -> {
            MemberVO vo = new MemberVO();
            BeanUtils.copyProperties(entity, vo);
            return vo;
        }).toList();

        Page<MemberVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public MemberVO getById(Long id) {
        Member entity = memberMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "会员不存在");
        }
        MemberVO vo = new MemberVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    @Override
    public MemberVO create(MemberDTO dto) {
        // 检查手机号是否已存在
        LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Member::getPhone, dto.getPhone());
        if (memberMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(ResultCode.DATA_EXIST, "该手机号已注册");
        }
        Member entity = new Member();
        BeanUtils.copyProperties(dto, entity);
        entity.setStatus(1);
        if (entity.getLevel() == null) {
            entity.setLevel("NORMAL");
        }
        memberMapper.insert(entity);
        return getById(entity.getId());
    }

    @Override
    public MemberVO update(Long id, MemberDTO dto) {
        Member entity = memberMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "会员不存在");
        }
        // 检查手机号唯一性
        if (!entity.getPhone().equals(dto.getPhone())) {
            LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Member::getPhone, dto.getPhone());
            if (memberMapper.selectCount(wrapper) > 0) {
                throw new BusinessException(ResultCode.DATA_EXIST, "该手机号已被其他会员使用");
            }
        }
        BeanUtils.copyProperties(dto, entity);
        entity.setId(id);
        memberMapper.updateById(entity);
        return getById(id);
    }

    @Override
    public void delete(Long id) {
        Member entity = memberMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "会员不存在");
        }
        memberMapper.deleteById(id);
    }
}