package com.pet.lifespan.controller.wx;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pet.lifespan.common.Result;
import com.pet.lifespan.entity.PetInfo;
import com.pet.lifespan.mapper.PetInfoMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 小程序端 - 宠物档案接口
 */
@Tag(name = "小程序-宠物档案")
@RestController
@RequestMapping("/api/wx/pets")
@RequiredArgsConstructor
public class WxPetController {

    private final PetInfoMapper petInfoMapper;

    @Operation(summary = "获取会员的宠物列表")
    @GetMapping
    public Result<List<PetInfo>> list(@RequestParam Long memberId) {
        LambdaQueryWrapper<PetInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PetInfo::getMemberId, memberId);
        wrapper.orderByDesc(PetInfo::getCreateTime);
        return Result.success(petInfoMapper.selectList(wrapper));
    }

    @Operation(summary = "获取宠物详情")
    @GetMapping("/{id}")
    public Result<PetInfo> detail(@PathVariable Long id) {
        PetInfo pet = petInfoMapper.selectById(id);
        if (pet == null) {
            return Result.error(404, "宠物不存在");
        }
        return Result.success(pet);
    }

    @Operation(summary = "添加宠物")
    @PostMapping
    public Result<PetInfo> add(@RequestBody PetInfo pet) {
        pet.setCreateTime(LocalDateTime.now());
        pet.setUpdateTime(LocalDateTime.now());
        pet.setStatus(1);
        petInfoMapper.insert(pet);
        return Result.success(pet);
    }

    @Operation(summary = "更新宠物信息")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody PetInfo pet) {
        pet.setId(id);
        pet.setUpdateTime(LocalDateTime.now());
        petInfoMapper.updateById(pet);
        return Result.success();
    }

    @Operation(summary = "删除宠物")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        petInfoMapper.deleteById(id);
        return Result.success();
    }
}