package com.pet.lifespan.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.lifespan.dto.MemberDTO;
import com.pet.lifespan.dto.MemberQueryDTO;
import com.pet.lifespan.vo.MemberVO;

/**
 * 会员服务接口
 */
public interface MemberService {

    Page<MemberVO> page(MemberQueryDTO query);

    MemberVO getById(Long id);

    MemberVO create(MemberDTO dto);

    MemberVO update(Long id, MemberDTO dto);

    void delete(Long id);
}