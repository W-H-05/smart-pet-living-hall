package com.pet.lifespan.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pet.lifespan.entity.PetInfo;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PetInfoMapper extends BaseMapper<PetInfo> {
}