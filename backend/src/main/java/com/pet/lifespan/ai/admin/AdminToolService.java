package com.pet.lifespan.ai.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.pet.lifespan.entity.*;
import com.pet.lifespan.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 管理员AI工具服务 - 提供所有管理台CRUD操作的工具函数
 * 供大模型通过function calling调用
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminToolService {

    private final PetInfoMapper petInfoMapper;
    private final MemberMapper memberMapper;
    private final FosterBedMapper fosterBedMapper;
    private final ServiceItemMapper serviceItemMapper;
    private final ServiceOrderMapper serviceOrderMapper;
    private final FosterOrderMapper fosterOrderMapper;
    private final GoodsOrderMapper goodsOrderMapper;
    private final HealthReportMapper healthReportMapper;
    private final KnowledgeDocMapper knowledgeDocMapper;
    private final GoodsMapper goodsMapper;

    // ==================== 统计概览 ====================

    @Tool(description = "获取管理台数据统计概览，包括宠物总数、会员总数、床位总数、各类订单数、健康报告数。返回JSON图表数据")
    public String getDashboardStats() {
        long petCount = petInfoMapper.selectCount(null);
        long memberCount = memberMapper.selectCount(null);
        long bedCount = fosterBedMapper.selectCount(null);
        long bedFree = fosterBedMapper.selectCount(
                new LambdaQueryWrapper<FosterBed>().eq(FosterBed::getStatus, "IDLE"));
        long serviceOrderCount = serviceOrderMapper.selectCount(null);
        long fosterOrderCount = fosterOrderMapper.selectCount(null);
        long goodsOrderCount = goodsOrderMapper.selectCount(null);
        long goodsCount = goodsMapper.selectCount(null);
        long healthReportCount = healthReportMapper.selectCount(null);

        ArrayNode cards = ChartDataBuilder.mapper().createArrayNode();
        cards.add(card("宠物总数", String.valueOf(petCount), "#409EFF", "pet"));
        cards.add(card("会员总数", String.valueOf(memberCount), "#67C23A", "member"));
        cards.add(card("空闲床位", String.valueOf(bedFree) + "/" + bedCount, "#E6A23C", "bed"));
        cards.add(card("商品总数", String.valueOf(goodsCount), "#909399", "goods"));
        cards.add(card("服务订单", String.valueOf(serviceOrderCount), "#F56C6C", "order"));
        cards.add(card("寄养订单", String.valueOf(fosterOrderCount), "#9B59B6", "foster"));
        cards.add(card("商品订单", String.valueOf(goodsOrderCount), "#1ABC9C", "goods-order"));
        cards.add(card("健康报告", String.valueOf(healthReportCount), "#E67E22", "report"));

        return ChartDataBuilder.wrapStatsCards(cards);
    }

    private ObjectNode card(String label, String value, String color, String icon) {
        ObjectNode c = ChartDataBuilder.mapper().createObjectNode();
        c.put("label", label);
        c.put("value", value);
        c.put("color", color);
        c.put("icon", icon);
        return c;
    }

    // ==================== 宠物档案 ====================

    @Tool(description = "查询宠物档案列表，支持按名称、物种、状态筛选，支持分页。返回JSON表格数据")
    public String queryPets(
            @ToolParam(description = "宠物名称，支持模糊搜索") String name,
            @ToolParam(description = "物种：DOG-狗，CAT-猫") String species,
            @ToolParam(description = "状态：1-在店，2-寄养中，3-离店") Integer status,
            @ToolParam(description = "页码，默认1") Integer page,
            @ToolParam(description = "每页数量，默认10") Integer size) {

        LambdaQueryWrapper<PetInfo> wrapper = new LambdaQueryWrapper<>();
        if (name != null && !name.isEmpty()) wrapper.like(PetInfo::getName, name);
        if (species != null && !species.isEmpty()) wrapper.eq(PetInfo::getSpecies, species);
        if (status != null) wrapper.eq(PetInfo::getStatus, status);
        wrapper.orderByDesc(PetInfo::getCreateTime);

        int p = page != null ? page : 1;
        int s = size != null ? size : 10;
        Page<PetInfo> result = petInfoMapper.selectPage(new Page<>(p, s), wrapper);

        if (result.getRecords().isEmpty()) {
            return "未查询到宠物档案记录";
        }

        ArrayNode rows = ChartDataBuilder.mapper().createArrayNode();
        for (PetInfo pet : result.getRecords()) {
            ArrayNode row = ChartDataBuilder.mapper().createArrayNode();
            row.add(pet.getId());
            row.add(pet.getName());
            row.add("DOG".equals(pet.getSpecies()) ? "狗" : "CAT".equals(pet.getSpecies()) ? "猫" : "其他");
            row.add(pet.getBreed() != null ? pet.getBreed() : "-");
            row.add(pet.getWeight() != null ? pet.getWeight().doubleValue() : 0);
            row.add(pet.getStatus() == 1 ? "在店" : pet.getStatus() == 2 ? "寄养中" : "离店");
            rows.add(row);
        }

        return ChartDataBuilder.wrapTable(
                "宠物档案列表（共" + result.getTotal() + "只）",
                new String[]{"ID", "名称", "物种", "品种", "体重(kg)", "状态"},
                rows);
    }

    @Tool(description = "根据ID查询宠物详细信息")
    public String getPetById(
            @ToolParam(description = "宠物ID，数据库主键") Long id) {
        PetInfo pet = petInfoMapper.selectById(id);
        if (pet == null) {
            return "未查询到该宠物信息，请确认ID是否正确";
        }
        return ChartDataBuilder.wrapResultTable("宠物详细信息 - " + pet.getName(),
                "ID", String.valueOf(pet.getId()),
                "名称", pet.getName(),
                "物种", "DOG".equals(pet.getSpecies()) ? "狗" : "CAT".equals(pet.getSpecies()) ? "猫" : "其他",
                "品种", pet.getBreed() != null ? pet.getBreed() : "未知",
                "性别", pet.getGender() == 1 ? "公" : pet.getGender() == 2 ? "母" : "未知",
                "体重", (pet.getWeight() != null ? pet.getWeight().toString() : "0") + " kg",
                "状态", pet.getStatus() == 1 ? "在店" : pet.getStatus() == 2 ? "寄养中" : "离店",
                "备注", pet.getRemark() != null ? pet.getRemark() : "无");
    }

    @Tool(description = "更新宠物档案信息")
    public String updatePet(
            @ToolParam(description = "宠物ID，必填") Long id,
            @ToolParam(description = "宠物名称") String name,
            @ToolParam(description = "物种：DOG-狗，CAT-猫") String species,
            @ToolParam(description = "品种") String breed,
            @ToolParam(description = "体重（kg）") Double weight,
            @ToolParam(description = "备注") String remark) {

        PetInfo pet = petInfoMapper.selectById(id);
        if (pet == null) {
            return "更新失败：宠物不存在，请确认ID是否正确";
        }
        if (name != null) pet.setName(name);
        if (species != null) pet.setSpecies(species);
        if (breed != null) pet.setBreed(breed);
        if (weight != null) pet.setWeight(BigDecimal.valueOf(weight));
        if (remark != null) pet.setRemark(remark);
        petInfoMapper.updateById(pet);
        return ChartDataBuilder.wrapResultTable("宠物档案更新结果",
                "ID", String.valueOf(id),
                "名称", pet.getName(),
                "状态", "更新成功");
    }

    @Tool(description = "新增宠物档案，必要字段：名称(name)、物种(species)、会员ID(memberId)。必须由用户明确提供这些字段后再执行")
    public String addPet(
            @ToolParam(description = "宠物名称，必填") String name,
            @ToolParam(description = "物种：DOG-狗，CAT-猫，必填") String species,
            @ToolParam(description = "所属会员ID，必填") Long memberId,
            @ToolParam(description = "品种") String breed,
            @ToolParam(description = "性别：1-公，2-母") Integer gender,
            @ToolParam(description = "体重（kg）") Double weight,
            @ToolParam(description = "备注") String remark) {

        if (name == null || name.isBlank()) return "新增失败：宠物名称(name)为必填字段，请要求用户提供";
        if (species == null || species.isBlank()) return "新增失败：物种(species)为必填字段，可选值DOG/CAT，请要求用户提供";
        if (memberId == null) return "新增失败：会员ID(memberId)为必填字段，请要求用户提供";

        PetInfo pet = new PetInfo();
        pet.setName(name);
        pet.setSpecies(species);
        pet.setMemberId(memberId);
        if (breed != null) pet.setBreed(breed);
        if (gender != null) pet.setGender(gender);
        if (weight != null) pet.setWeight(BigDecimal.valueOf(weight));
        if (remark != null) pet.setRemark(remark);
        pet.setStatus(1); // 默认在店

        petInfoMapper.insert(pet);
        return ChartDataBuilder.wrapResultTable("新增宠物档案结果",
                "ID", String.valueOf(pet.getId()),
                "名称", pet.getName(),
                "物种", "DOG".equals(species) ? "狗" : "猫",
                "品种", breed != null ? breed : "-",
                "状态", "在店");
    }

    @Tool(description = "删除宠物档案，此操作不可逆！")
    public String deletePet(
            @ToolParam(description = "宠物ID，必填") Long id) {

        if (id == null) return "删除失败：宠物ID为必填字段";
        PetInfo pet = petInfoMapper.selectById(id);
        if (pet == null) return "删除失败：宠物不存在，请确认ID是否正确";
        petInfoMapper.deleteById(id);
        return ChartDataBuilder.wrapResultTable("宠物档案删除结果",
                "ID", String.valueOf(id),
                "名称", pet.getName(),
                "操作", "已删除（不可逆）");
    }

    // ==================== 会员管理 ====================

    @Tool(description = "查询会员列表，支持按昵称、手机号、等级筛选，支持分页。返回JSON表格数据")
    public String queryMembers(
            @ToolParam(description = "会员昵称，支持模糊搜索") String nickname,
            @ToolParam(description = "手机号") String phone,
            @ToolParam(description = "会员等级：NORMAL-普通，SILVER-银卡，GOLD-金卡，DIAMOND-钻石") String level,
            @ToolParam(description = "页码，默认1") Integer page,
            @ToolParam(description = "每页数量，默认10") Integer size) {

        LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();
        if (nickname != null && !nickname.isEmpty()) wrapper.like(Member::getNickname, nickname);
        if (phone != null && !phone.isEmpty()) wrapper.eq(Member::getPhone, phone);
        if (level != null && !level.isEmpty()) wrapper.eq(Member::getLevel, level);
        wrapper.orderByDesc(Member::getCreateTime);

        int p = page != null ? page : 1;
        int s = size != null ? size : 10;
        Page<Member> result = memberMapper.selectPage(new Page<>(p, s), wrapper);

        if (result.getRecords().isEmpty()) {
            return "未查询到会员记录";
        }

        ArrayNode rows = ChartDataBuilder.mapper().createArrayNode();
        for (Member m : result.getRecords()) {
            ArrayNode row = ChartDataBuilder.mapper().createArrayNode();
            row.add(m.getId());
            row.add(m.getNickname());
            row.add(m.getPhone() != null ? m.getPhone() : "-");
            row.add(levelLabel(m.getLevel()));
            row.add(m.getStatus() == 1 ? "正常" : "禁用");
            row.add(m.getPoints() != null ? m.getPoints() : 0);
            row.add(m.getBalance() != null ? m.getBalance().doubleValue() : 0);
            rows.add(row);
        }

        String table = ChartDataBuilder.wrapTable(
                "会员列表（共" + result.getTotal() + "人）",
                new String[]{"ID", "昵称", "手机号", "等级", "状态", "积分", "余额(元)"},
                rows);

        // 等级分布饼图
        List<Member> allMembers = memberMapper.selectList(null);
        long diamondCount = allMembers.stream().filter(m -> "DIAMOND".equals(m.getLevel())).count();
        long goldCount = allMembers.stream().filter(m -> "GOLD".equals(m.getLevel())).count();
        long silverCount = allMembers.stream().filter(m -> "SILVER".equals(m.getLevel())).count();
        long normalCount = allMembers.stream().filter(m -> m.getLevel() == null || "NORMAL".equals(m.getLevel())).count();

        ArrayNode pieItems = ChartDataBuilder.mapper().createArrayNode();
        pieItems.add(pieItem("钻石会员", (int) diamondCount, "#9B59B6"));
        pieItems.add(pieItem("金卡会员", (int) goldCount, "#F39C12"));
        pieItems.add(pieItem("银卡会员", (int) silverCount, "#BDC3C7"));
        pieItems.add(pieItem("普通会员", (int) normalCount, "#3498DB"));
        String pie = ChartDataBuilder.wrapPieChart("会员等级分布", "name", "value", pieItems);

        return table + "\n" + pie;
    }

    private ObjectNode pieItem(String name, int value, String color) {
        ObjectNode item = ChartDataBuilder.mapper().createObjectNode();
        item.put("name", name);
        item.put("value", value);
        item.put("color", color);
        return item;
    }

    private String levelLabel(String level) {
        if (level == null) return "普通";
        return switch (level) {
            case "DIAMOND" -> "钻石";
            case "GOLD" -> "金卡";
            case "SILVER" -> "银卡";
            default -> "普通";
        };
    }

    @Tool(description = "更新会员等级。等级可选：NORMAL-普通，SILVER-银卡，GOLD-金卡，DIAMOND-钻石")
    public String updateMemberLevel(
            @ToolParam(description = "会员ID，必填") Long id,
            @ToolParam(description = "新等级：NORMAL/SILVER/GOLD/DIAMOND，必填") String level) {

        Member member = memberMapper.selectById(id);
        if (member == null) {
            return "更新失败：会员不存在，请确认ID是否正确";
        }
        member.setLevel(level);
        memberMapper.updateById(member);
        return ChartDataBuilder.wrapResultTable("会员等级更新结果",
                "ID", String.valueOf(id),
                "昵称", member.getNickname(),
                "新等级", levelLabel(level));
    }

    @Tool(description = "新增会员，必要字段：昵称(nickname)、手机号(phone)。必须由用户明确提供这些字段后再执行")
    public String addMember(
            @ToolParam(description = "会员昵称，必填") String nickname,
            @ToolParam(description = "手机号，必填") String phone,
            @ToolParam(description = "真实姓名") String realName,
            @ToolParam(description = "性别：1-男，2-女") Integer gender,
            @ToolParam(description = "初始等级：NORMAL/SILVER/GOLD/DIAMOND，默认NORMAL") String level,
            @ToolParam(description = "备注") String remark) {

        if (nickname == null || nickname.isBlank()) return "新增失败：昵称(nickname)为必填字段，请要求用户提供";
        if (phone == null || phone.isBlank()) return "新增失败：手机号(phone)为必填字段，请要求用户提供";

        Member member = new Member();
        member.setNickname(nickname);
        member.setPhone(phone);
        if (realName != null) member.setRealName(realName);
        if (gender != null) member.setGender(gender);
        member.setLevel(level != null ? level : "NORMAL");
        member.setPoints(0);
        member.setBalance(BigDecimal.ZERO);
        member.setTotalConsumption(BigDecimal.ZERO);
        member.setStatus(1);
        if (remark != null) member.setRemark(remark);

        memberMapper.insert(member);
        return ChartDataBuilder.wrapResultTable("新增会员结果",
                "ID", String.valueOf(member.getId()),
                "昵称", member.getNickname(),
                "手机号", member.getPhone(),
                "等级", levelLabel(member.getLevel()));
    }

    @Tool(description = "更新会员信息。可更新昵称、手机号、姓名、性别、等级、备注")
    public String updateMember(
            @ToolParam(description = "会员ID，必填") Long id,
            @ToolParam(description = "昵称") String nickname,
            @ToolParam(description = "手机号") String phone,
            @ToolParam(description = "真实姓名") String realName,
            @ToolParam(description = "性别：1-男，2-女") Integer gender,
            @ToolParam(description = "等级：NORMAL/SILVER/GOLD/DIAMOND") String level,
            @ToolParam(description = "备注") String remark) {

        Member member = memberMapper.selectById(id);
        if (member == null) return "更新失败：会员不存在，请确认ID是否正确";
        if (nickname != null) member.setNickname(nickname);
        if (phone != null) member.setPhone(phone);
        if (realName != null) member.setRealName(realName);
        if (gender != null) member.setGender(gender);
        if (level != null) member.setLevel(level);
        if (remark != null) member.setRemark(remark);
        memberMapper.updateById(member);
        return ChartDataBuilder.wrapResultTable("会员信息更新结果",
                "ID", String.valueOf(id),
                "昵称", member.getNickname(),
                "手机号", member.getPhone() != null ? member.getPhone() : "-",
                "等级", levelLabel(member.getLevel()));
    }

    @Tool(description = "删除会员，此操作不可逆！")
    public String deleteMember(
            @ToolParam(description = "会员ID，必填") Long id) {

        if (id == null) return "删除失败：会员ID为必填字段";
        Member member = memberMapper.selectById(id);
        if (member == null) return "删除失败：会员不存在，请确认ID是否正确";
        memberMapper.deleteById(id);
        return ChartDataBuilder.wrapResultTable("会员删除结果",
                "ID", String.valueOf(id),
                "昵称", member.getNickname(),
                "操作", "已删除（不可逆）");
    }

    // ==================== 寄养床位 ====================

    @Tool(description = "查询寄养床位列表，支持按状态、类型筛选。返回JSON表格数据。状态：IDLE-空闲，OCCUPIED-占用，MAINTENANCE-维护")
    public String queryFosterBeds(
            @ToolParam(description = "床位状态：IDLE-空闲，OCCUPIED-占用，MAINTENANCE-维护") String status,
            @ToolParam(description = "床位类型：SMALL-小型，MEDIUM-中型，LARGE-大型") String bedType) {

        LambdaQueryWrapper<FosterBed> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) wrapper.eq(FosterBed::getStatus, status);
        if (bedType != null && !bedType.isEmpty()) wrapper.eq(FosterBed::getType, bedType);
        wrapper.orderByAsc(FosterBed::getBedNo);

        List<FosterBed> beds = fosterBedMapper.selectList(wrapper);
        if (beds.isEmpty()) {
            return "未查询到床位记录";
        }

        ArrayNode rows = ChartDataBuilder.mapper().createArrayNode();
        for (FosterBed b : beds) {
            String statusLabel = switch (b.getStatus()) {
                case "IDLE" -> "空闲";
                case "OCCUPIED" -> "占用";
                case "MAINTENANCE" -> "维护";
                default -> "未知";
            };
            ArrayNode row = ChartDataBuilder.mapper().createArrayNode();
            row.add(b.getId());
            row.add(b.getBedNo());
            row.add(b.getName());
            row.add(b.getType());
            row.add(b.getPricePerDay() != null ? b.getPricePerDay().doubleValue() : 0);
            row.add(statusLabel);
            rows.add(row);
        }

        return ChartDataBuilder.wrapTable(
                "寄养床位列表（共" + beds.size() + "个）",
                new String[]{"ID", "床位号", "名称", "类型", "价格(元/天)", "状态"},
                rows);
    }

    @Tool(description = "更新床位状态。状态：IDLE-空闲，OCCUPIED-占用，MAINTENANCE-维护")
    public String updateBedStatus(
            @ToolParam(description = "床位ID，必填") Long id,
            @ToolParam(description = "新状态：IDLE/OCCUPIED/MAINTENANCE，必填") String status) {

        FosterBed bed = fosterBedMapper.selectById(id);
        if (bed == null) {
            return "更新失败：床位不存在，请确认ID是否正确";
        }
        String statusLabel = switch (status) {
            case "IDLE" -> "空闲";
            case "OCCUPIED" -> "占用";
            case "MAINTENANCE" -> "维护";
            default -> "未知";
        };
        bed.setStatus(status);
        fosterBedMapper.updateById(bed);
        return ChartDataBuilder.wrapResultTable("床位状态更新结果",
                "ID", String.valueOf(id),
                "床位号", bed.getBedNo(),
                "名称", bed.getName(),
                "新状态", statusLabel);
    }

    @Tool(description = "新增寄养床位，必要字段：床位号(bedNo)、名称(name)、类型(type)、价格(pricePerDay)。必须由用户明确提供这些字段后再执行")
    public String addFosterBed(
            @ToolParam(description = "床位编号，必填") String bedNo,
            @ToolParam(description = "床位名称，必填") String name,
            @ToolParam(description = "床位类型：SMALL-小型，MEDIUM-中型，LARGE-大型，必填") String type,
            @ToolParam(description = "每日价格(元)，必填") Double pricePerDay,
            @ToolParam(description = "尺寸描述") String sizeDesc,
            @ToolParam(description = "设施说明") String facilities,
            @ToolParam(description = "备注") String remark) {

        if (bedNo == null || bedNo.isBlank()) return "新增失败：床位号(bedNo)为必填字段，请要求用户提供";
        if (name == null || name.isBlank()) return "新增失败：名称(name)为必填字段，请要求用户提供";
        if (type == null || type.isBlank()) return "新增失败：类型(type)为必填字段，可选值SMALL/MEDIUM/LARGE，请要求用户提供";
        if (pricePerDay == null) return "新增失败：价格(pricePerDay)为必填字段，请要求用户提供";

        FosterBed bed = new FosterBed();
        bed.setBedNo(bedNo);
        bed.setName(name);
        bed.setType(type);
        bed.setPricePerDay(BigDecimal.valueOf(pricePerDay));
        bed.setStatus("IDLE");
        if (sizeDesc != null) bed.setSizeDesc(sizeDesc);
        if (facilities != null) bed.setFacilities(facilities);
        if (remark != null) bed.setRemark(remark);

        fosterBedMapper.insert(bed);
        String typeLabel = switch (bed.getType()) {
            case "SMALL" -> "小型"; case "MEDIUM" -> "中型"; case "LARGE" -> "大型"; default -> bed.getType();
        };
        return ChartDataBuilder.wrapResultTable("新增床位结果",
                "ID", String.valueOf(bed.getId()),
                "床位号", bed.getBedNo(),
                "名称", bed.getName(),
                "类型", typeLabel,
                "价格", bed.getPricePerDay() + "元/天");
    }

    @Tool(description = "更新寄养床位信息。可更新编号、名称、类型、价格、尺寸、设施、备注")
    public String updateFosterBed(
            @ToolParam(description = "床位ID，必填") Long id,
            @ToolParam(description = "床位编号") String bedNo,
            @ToolParam(description = "床位名称") String name,
            @ToolParam(description = "床位类型：SMALL/MEDIUM/LARGE") String type,
            @ToolParam(description = "每日价格(元)") Double pricePerDay,
            @ToolParam(description = "尺寸描述") String sizeDesc,
            @ToolParam(description = "设施说明") String facilities,
            @ToolParam(description = "备注") String remark) {

        FosterBed bed = fosterBedMapper.selectById(id);
        if (bed == null) return "更新失败：床位不存在，请确认ID是否正确";
        if (bedNo != null) bed.setBedNo(bedNo);
        if (name != null) bed.setName(name);
        if (type != null) bed.setType(type);
        if (pricePerDay != null) bed.setPricePerDay(BigDecimal.valueOf(pricePerDay));
        if (sizeDesc != null) bed.setSizeDesc(sizeDesc);
        if (facilities != null) bed.setFacilities(facilities);
        if (remark != null) bed.setRemark(remark);
        fosterBedMapper.updateById(bed);
        return ChartDataBuilder.wrapResultTable("床位信息更新结果",
                "ID", String.valueOf(id),
                "床位号", bed.getBedNo(),
                "名称", bed.getName(),
                "状态", "更新成功");
    }

    @Tool(description = "删除寄养床位，此操作不可逆！")
    public String deleteFosterBed(
            @ToolParam(description = "床位ID，必填") Long id) {

        if (id == null) return "删除失败：床位ID为必填字段";
        FosterBed bed = fosterBedMapper.selectById(id);
        if (bed == null) return "删除失败：床位不存在，请确认ID是否正确";
        fosterBedMapper.deleteById(id);
        return ChartDataBuilder.wrapResultTable("床位删除结果",
                "ID", String.valueOf(id),
                "床位号", bed.getBedNo(),
                "名称", bed.getName(),
                "操作", "已删除（不可逆）");
    }

    // ==================== 服务项目 ====================

    @Tool(description = "查询服务项目列表，支持按分类、状态筛选。返回JSON表格数据")
    public String queryServiceItems(
            @ToolParam(description = "服务分类：WASH-洗护，BEAUTY-美容，MEDICAL-诊疗") String category,
            @ToolParam(description = "状态：0-下架，1-上架") Integer status) {

        LambdaQueryWrapper<ServiceItem> wrapper = new LambdaQueryWrapper<>();
        if (category != null && !category.isEmpty()) wrapper.eq(ServiceItem::getCategory, category);
        if (status != null) wrapper.eq(ServiceItem::getStatus, status);
        wrapper.orderByDesc(ServiceItem::getCreateTime);

        List<ServiceItem> items = serviceItemMapper.selectList(wrapper);
        if (items.isEmpty()) {
            return "未查询到服务项目记录。";
        }

        ArrayNode rows = ChartDataBuilder.mapper().createArrayNode();
        for (ServiceItem s : items) {
            ArrayNode row = ChartDataBuilder.mapper().createArrayNode();
            row.add(s.getId());
            row.add(s.getName());
            row.add(categoryLabel(s.getCategory()));
            row.add(s.getPrice() != null ? s.getPrice().doubleValue() : 0);
            row.add(s.getDuration() != null ? s.getDuration() : 0);
            row.add(s.getStatus() == 1 ? "上架" : "下架");
            rows.add(row);
        }

        return ChartDataBuilder.wrapTable(
                "服务项目列表（共" + items.size() + "个）",
                new String[]{"ID", "名称", "分类", "价格(元)", "时长(分钟)", "状态"},
                rows);
    }

    private String categoryLabel(String category) {
        if (category == null) return "未知";
        return switch (category) {
            case "WASH" -> "洗护";
            case "BEAUTY" -> "美容";
            case "MEDICAL" -> "诊疗";
            default -> category;
        };
    }

    @Tool(description = "切换服务项目上架/下架状态。状态：0-下架，1-上架")
    public String toggleServiceItemStatus(
            @ToolParam(description = "服务项目ID，必填") Long id,
            @ToolParam(description = "新状态：0-下架，1-上架，必填") Integer status) {

        ServiceItem item = serviceItemMapper.selectById(id);
        if (item == null) {
            return "操作失败：服务项目不存在，请确认ID是否正确";
        }
        item.setStatus(status);
        serviceItemMapper.updateById(item);
        return ChartDataBuilder.wrapResultTable("服务项目状态更新结果",
                "ID", String.valueOf(id),
                "名称", item.getName(),
                "新状态", status == 1 ? "上架" : "下架");
    }

    @Tool(description = "新增服务项目，必要字段：名称(name)、分类(category)、价格(price)。必须由用户明确提供这些字段后再执行")
    public String addServiceItem(
            @ToolParam(description = "服务名称，必填") String name,
            @ToolParam(description = "服务分类：WASH-洗护，BEAUTY-美容，MEDICAL-诊疗，必填") String category,
            @ToolParam(description = "价格(元)，必填") Double price,
            @ToolParam(description = "服务时长(分钟)") Integer duration,
            @ToolParam(description = "服务描述") String description) {

        if (name == null || name.isBlank()) return "新增失败：名称(name)为必填字段，请要求用户提供";
        if (category == null || category.isBlank()) return "新增失败：分类(category)为必填字段，可选值WASH/BEAUTY/MEDICAL，请要求用户提供";
        if (price == null) return "新增失败：价格(price)为必填字段，请要求用户提供";

        ServiceItem item = new ServiceItem();
        item.setName(name);
        item.setCategory(category);
        item.setPrice(BigDecimal.valueOf(price));
        item.setStatus(1);
        if (duration != null) item.setDuration(duration);
        if (description != null) item.setDescription(description);

        serviceItemMapper.insert(item);
        return ChartDataBuilder.wrapResultTable("新增服务项目结果",
                "ID", String.valueOf(item.getId()),
                "名称", item.getName(),
                "分类", categoryLabel(category),
                "价格", price + "元");
    }

    @Tool(description = "更新服务项目信息。可更新名称、分类、价格、时长、描述")
    public String updateServiceItem(
            @ToolParam(description = "服务项目ID，必填") Long id,
            @ToolParam(description = "服务名称") String name,
            @ToolParam(description = "服务分类：WASH/BEAUTY/MEDICAL") String category,
            @ToolParam(description = "价格(元)") Double price,
            @ToolParam(description = "服务时长(分钟)") Integer duration,
            @ToolParam(description = "服务描述") String description) {

        ServiceItem item = serviceItemMapper.selectById(id);
        if (item == null) return "更新失败：服务项目不存在，请确认ID是否正确";
        if (name != null) item.setName(name);
        if (category != null) item.setCategory(category);
        if (price != null) item.setPrice(BigDecimal.valueOf(price));
        if (duration != null) item.setDuration(duration);
        if (description != null) item.setDescription(description);
        serviceItemMapper.updateById(item);
        return ChartDataBuilder.wrapResultTable("服务项目更新结果",
                "ID", String.valueOf(id),
                "名称", item.getName(),
                "状态", "更新成功");
    }

    @Tool(description = "删除服务项目，此操作不可逆！")
    public String deleteServiceItem(
            @ToolParam(description = "服务项目ID，必填") Long id) {

        if (id == null) return "删除失败：服务项目ID为必填字段";
        ServiceItem item = serviceItemMapper.selectById(id);
        if (item == null) return "删除失败：服务项目不存在，请确认ID是否正确";
        serviceItemMapper.deleteById(id);
        return ChartDataBuilder.wrapResultTable("服务项目删除结果",
                "ID", String.valueOf(id),
                "名称", item.getName(),
                "操作", "已删除（不可逆）");
    }

    // ==================== 订单管理 ====================

    @Tool(description = "查询服务订单列表，支持按状态筛选和分页。返回JSON表格数据。状态：PENDING-待确认，CONFIRMED-已确认，IN_PROGRESS-服务中，COMPLETED-已完成，CANCELLED-已取消")
    public String queryServiceOrders(
            @ToolParam(description = "订单状态：PENDING/CONFIRMED/IN_PROGRESS/COMPLETED/CANCELLED") String status,
            @ToolParam(description = "页码，默认1") Integer page,
            @ToolParam(description = "每页数量，默认10") Integer size) {

        LambdaQueryWrapper<ServiceOrder> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) wrapper.eq(ServiceOrder::getStatus, status);
        wrapper.orderByDesc(ServiceOrder::getCreateTime);

        int p = page != null ? page : 1;
        int s = size != null ? size : 10;
        Page<ServiceOrder> result = serviceOrderMapper.selectPage(new Page<>(p, s), wrapper);

        if (result.getRecords().isEmpty()) {
            return "未查询到服务订单记录。";
        }

        ArrayNode rows = ChartDataBuilder.mapper().createArrayNode();
        for (ServiceOrder o : result.getRecords()) {
            ArrayNode row = ChartDataBuilder.mapper().createArrayNode();
            row.add(o.getId());
            row.add(o.getOrderNo());
            row.add(o.getMemberId());
            row.add(o.getPrice() != null ? o.getPrice().doubleValue() : 0);
            row.add(serviceOrderStatusLabel(o.getStatus()));
            row.add(o.getCreateTime() != null ? o.getCreateTime().toString() : "-");
            rows.add(row);
        }

        return ChartDataBuilder.wrapTable(
                "服务订单列表（第" + p + "页，共" + result.getTotal() + "条）",
                new String[]{"ID", "订单号", "会员ID", "金额(元)", "状态", "创建时间"},
                rows);
    }

    private String serviceOrderStatusLabel(String status) {
        if (status == null) return "未知";
        return switch (status) {
            case "PENDING" -> "待确认";
            case "CONFIRMED" -> "已确认";
            case "IN_PROGRESS" -> "服务中";
            case "COMPLETED" -> "已完成";
            case "CANCELLED" -> "已取消";
            default -> status;
        };
    }

    @Tool(description = "新增服务订单，必要字段：会员ID(memberId)、服务项目ID(serviceItemId)。必须由用户明确提供这些字段后再执行")
    public String addServiceOrder(
            @ToolParam(description = "会员ID，必填") Long memberId,
            @ToolParam(description = "服务项目ID，必填") Long serviceItemId,
            @ToolParam(description = "宠物ID") Long petId,
            @ToolParam(description = "备注") String remark) {

        if (memberId == null) return "新增失败：会员ID(memberId)为必填字段，请要求用户提供";
        if (serviceItemId == null) return "新增失败：服务项目ID(serviceItemId)为必填字段，请要求用户提供";

        ServiceItem serviceItem = serviceItemMapper.selectById(serviceItemId);
        if (serviceItem == null) return "新增失败：服务项目不存在，请确认serviceItemId是否正确";

        ServiceOrder order = new ServiceOrder();
        order.setOrderNo("SO" + System.currentTimeMillis());
        order.setMemberId(memberId);
        order.setServiceItemId(serviceItemId);
        order.setServiceName(serviceItem.getName());
        order.setCategory(serviceItem.getCategory());
        order.setPrice(serviceItem.getPrice());
        order.setStatus("PENDING");
        if (petId != null) order.setPetId(petId);
        if (remark != null) order.setRemark(remark);

        serviceOrderMapper.insert(order);
        return ChartDataBuilder.wrapResultTable("新增服务订单结果",
                "订单号", order.getOrderNo(),
                "服务项目", serviceItem.getName(),
                "金额", serviceItem.getPrice() + "元",
                "状态", "待确认");
    }

    @Tool(description = "更新服务订单状态。状态：PENDING/CONFIRMED/IN_PROGRESS/COMPLETED/CANCELLED")
    public String updateServiceOrder(
            @ToolParam(description = "服务订单ID，必填") Long id,
            @ToolParam(description = "新状态：PENDING/CONFIRMED/IN_PROGRESS/COMPLETED/CANCELLED") String status,
            @ToolParam(description = "取消原因（取消时填写）") String cancelReason) {

        ServiceOrder order = serviceOrderMapper.selectById(id);
        if (order == null) return "更新失败：服务订单不存在，请确认ID是否正确";
        if (status != null) order.setStatus(status);
        if (cancelReason != null) order.setCancelReason(cancelReason);
        serviceOrderMapper.updateById(order);
        return ChartDataBuilder.wrapResultTable("服务订单状态更新结果",
                "订单号", order.getOrderNo(),
                "新状态", serviceOrderStatusLabel(status));
    }

    @Tool(description = "删除服务订单，此操作不可逆！")
    public String deleteServiceOrder(
            @ToolParam(description = "服务订单ID，必填") Long id) {

        if (id == null) return "删除失败：订单ID为必填字段";
        ServiceOrder order = serviceOrderMapper.selectById(id);
        if (order == null) return "删除失败：服务订单不存在，请确认ID是否正确";
        serviceOrderMapper.deleteById(id);
        return ChartDataBuilder.wrapResultTable("服务订单删除结果",
                "订单号", order.getOrderNo(),
                "操作", "已删除（不可逆）");
    }

    @Tool(description = "查询寄养订单列表，支持按状态筛选和分页。返回JSON表格数据。状态：PENDING-待确认，CONFIRMED-已确认，CHECKED_IN-已入住，CHECKED_OUT-已退房，CANCELLED-已取消")
    public String queryFosterOrders(
            @ToolParam(description = "订单状态：PENDING/CONFIRMED/CHECKED_IN/CHECKED_OUT/CANCELLED") String status,
            @ToolParam(description = "页码，默认1") Integer page,
            @ToolParam(description = "每页数量，默认10") Integer size) {

        LambdaQueryWrapper<FosterOrder> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) wrapper.eq(FosterOrder::getStatus, status);
        wrapper.orderByDesc(FosterOrder::getCreateTime);

        int p = page != null ? page : 1;
        int s = size != null ? size : 10;
        Page<FosterOrder> result = fosterOrderMapper.selectPage(new Page<>(p, s), wrapper);

        if (result.getRecords().isEmpty()) {
            return "未查询到寄养订单记录。";
        }

        ArrayNode rows = ChartDataBuilder.mapper().createArrayNode();
        for (FosterOrder o : result.getRecords()) {
            ArrayNode row = ChartDataBuilder.mapper().createArrayNode();
            row.add(o.getId());
            row.add(o.getOrderNo());
            row.add(o.getTotalAmount() != null ? o.getTotalAmount().doubleValue() : 0);
            row.add(fosterOrderStatusLabel(o.getStatus()));
            row.add(o.getCreateTime() != null ? o.getCreateTime().toString() : "-");
            rows.add(row);
        }

        return ChartDataBuilder.wrapTable(
                "寄养订单列表（第" + p + "页，共" + result.getTotal() + "条）",
                new String[]{"ID", "订单号", "金额(元)", "状态", "创建时间"},
                rows);
    }

    private String fosterOrderStatusLabel(String status) {
        if (status == null) return "未知";
        return switch (status) {
            case "PENDING" -> "待确认";
            case "CONFIRMED" -> "已确认";
            case "CHECKED_IN" -> "已入住";
            case "CHECKED_OUT" -> "已退房";
            case "CANCELLED" -> "已取消";
            default -> status;
        };
    }

    @Tool(description = "新增寄养订单，必要字段：会员ID(memberId)、宠物ID(petId)、床位ID(bedId)。必须由用户明确提供这些字段后再执行")
    public String addFosterOrder(
            @ToolParam(description = "会员ID，必填") Long memberId,
            @ToolParam(description = "宠物ID，必填") Long petId,
            @ToolParam(description = "床位ID，必填") Long bedId,
            @ToolParam(description = "入住天数") Integer days,
            @ToolParam(description = "特殊要求") String specialRequirements,
            @ToolParam(description = "备注") String remark) {

        if (memberId == null) return "新增失败：会员ID(memberId)为必填字段，请要求用户提供";
        if (petId == null) return "新增失败：宠物ID(petId)为必填字段，请要求用户提供";
        if (bedId == null) return "新增失败：床位ID(bedId)为必填字段，请要求用户提供";

        FosterBed bed = fosterBedMapper.selectById(bedId);
        if (bed == null) return "新增失败：床位不存在，请确认bedId是否正确";
        if (!"IDLE".equals(bed.getStatus())) return "新增失败：床位" + bed.getBedNo() + "当前状态为「" + bed.getStatus() + "」，无法使用";

        FosterOrder order = new FosterOrder();
        order.setOrderNo("FO" + System.currentTimeMillis());
        order.setMemberId(memberId);
        order.setPetId(petId);
        order.setBedId(bedId);
        order.setPricePerDay(bed.getPricePerDay());
        order.setStatus("PENDING");
        if (days != null) {
            order.setDays(days);
            order.setTotalAmount(bed.getPricePerDay().multiply(BigDecimal.valueOf(days)));
        }
        if (specialRequirements != null) order.setSpecialRequirements(specialRequirements);
        if (remark != null) order.setRemark(remark);

        fosterOrderMapper.insert(order);
        return ChartDataBuilder.wrapResultTable("新增寄养订单结果",
                "订单号", order.getOrderNo(),
                "床位", bed.getBedNo(),
                "价格", bed.getPricePerDay() + "元/天",
                "状态", "待确认");
    }

    @Tool(description = "更新寄养订单状态。状态：PENDING/CONFIRMED/CHECKED_IN/CHECKED_OUT/CANCELLED")
    public String updateFosterOrder(
            @ToolParam(description = "寄养订单ID，必填") Long id,
            @ToolParam(description = "新状态：PENDING/CONFIRMED/CHECKED_IN/CHECKED_OUT/CANCELLED") String status,
            @ToolParam(description = "取消原因（取消时填写）") String cancelReason) {

        FosterOrder order = fosterOrderMapper.selectById(id);
        if (order == null) return "更新失败：寄养订单不存在，请确认ID是否正确";
        if (status != null) order.setStatus(status);
        if (cancelReason != null) order.setCancelReason(cancelReason);
        fosterOrderMapper.updateById(order);
        return ChartDataBuilder.wrapResultTable("寄养订单状态更新结果",
                "订单号", order.getOrderNo(),
                "新状态", fosterOrderStatusLabel(status));
    }

    @Tool(description = "删除寄养订单，此操作不可逆！")
    public String deleteFosterOrder(
            @ToolParam(description = "寄养订单ID，必填") Long id) {

        if (id == null) return "删除失败：订单ID为必填字段";
        FosterOrder order = fosterOrderMapper.selectById(id);
        if (order == null) return "删除失败：寄养订单不存在，请确认ID是否正确";
        fosterOrderMapper.deleteById(id);
        return ChartDataBuilder.wrapResultTable("寄养订单删除结果",
                "订单号", order.getOrderNo(),
                "操作", "已删除（不可逆）");
    }

    // ==================== 商品订单 ====================

    @Tool(description = "查询商品订单列表，支持按状态筛选和分页。返回JSON表格数据")
    public String queryGoodsOrders(
            @ToolParam(description = "订单状态：PENDING-待付款，PAID-已付款，SHIPPED-已发货，RECEIVED-已收货，COMPLETED-已完成，CANCELLED-已取消") String status,
            @ToolParam(description = "页码，默认1") Integer page,
            @ToolParam(description = "每页数量，默认10") Integer size) {

        LambdaQueryWrapper<GoodsOrder> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) wrapper.eq(GoodsOrder::getStatus, status);
        wrapper.orderByDesc(GoodsOrder::getCreateTime);

        int p = page != null ? page : 1;
        int s = size != null ? size : 10;
        Page<GoodsOrder> result = goodsOrderMapper.selectPage(new Page<>(p, s), wrapper);

        if (result.getRecords().isEmpty()) {
            return "未查询到商品订单记录。";
        }

        ArrayNode rows = ChartDataBuilder.mapper().createArrayNode();
        for (GoodsOrder o : result.getRecords()) {
            ArrayNode row = ChartDataBuilder.mapper().createArrayNode();
            row.add(o.getId());
            row.add(o.getOrderNo());
            row.add(o.getMemberId());
            row.add(o.getTotalAmount() != null ? o.getTotalAmount().doubleValue() : 0);
            row.add(goodsOrderStatusLabel(o.getStatus()));
            row.add(o.getCreateTime() != null ? o.getCreateTime().toString() : "-");
            rows.add(row);
        }

        return ChartDataBuilder.wrapTable(
                "商品订单列表（第" + p + "页，共" + result.getTotal() + "条）",
                new String[]{"ID", "订单号", "会员ID", "金额(元)", "状态", "创建时间"},
                rows);
    }

    private String goodsOrderStatusLabel(String status) {
        if (status == null) return "未知";
        return switch (status) {
            case "PENDING" -> "待付款";
            case "PAID" -> "已付款";
            case "SHIPPED" -> "已发货";
            case "RECEIVED" -> "已收货";
            case "COMPLETED" -> "已完成";
            case "CANCELLED" -> "已取消";
            default -> status;
        };
    }

    // ==================== 健康报告 ====================

    @Tool(description = "查询健康报告列表，支持按报告类型筛选和分页。返回JSON表格数据。报告类型：CHECKUP-体检，VACCINE-疫苗，CARE-养护方案，OTHER-其他")
    public String queryHealthReports(
            @ToolParam(description = "报告类型：CHECKUP/VACCINE/CARE/OTHER") String reportType,
            @ToolParam(description = "页码，默认1") Integer page,
            @ToolParam(description = "每页数量，默认10") Integer size) {

        LambdaQueryWrapper<HealthReport> wrapper = new LambdaQueryWrapper<>();
        if (reportType != null && !reportType.isEmpty()) wrapper.eq(HealthReport::getReportType, reportType);
        wrapper.orderByDesc(HealthReport::getCreateTime);

        int p = page != null ? page : 1;
        int s = size != null ? size : 10;
        Page<HealthReport> result = healthReportMapper.selectPage(new Page<>(p, s), wrapper);

        if (result.getRecords().isEmpty()) {
            return "未查询到健康报告记录。";
        }

        ArrayNode rows = ChartDataBuilder.mapper().createArrayNode();
        for (HealthReport r : result.getRecords()) {
            ArrayNode row = ChartDataBuilder.mapper().createArrayNode();
            row.add(r.getId());
            row.add(r.getPetId());
            row.add(reportTypeLabel(r.getReportType()));
            row.add(r.getTitle());
            row.add(r.getDoctorName() != null ? r.getDoctorName() : "未知");
            row.add(r.getCheckDate() != null ? r.getCheckDate().toString() : "-");
            rows.add(row);
        }

        return ChartDataBuilder.wrapTable(
                "健康报告列表（第" + p + "页，共" + result.getTotal() + "条）",
                new String[]{"ID", "宠物ID", "报告类型", "标题", "医师", "检查日期"},
                rows);
    }

    private String reportTypeLabel(String type) {
        if (type == null) return "未知";
        return switch (type) {
            case "CHECKUP" -> "体检";
            case "VACCINE" -> "疫苗";
            case "CARE" -> "养护方案";
            default -> type;
        };
    }

    @Tool(description = "新增健康报告，必要字段：宠物ID(petId)、会员ID(memberId)、报告类型(reportType)、标题(title)。必须由用户明确提供这些字段后再执行")
    public String addHealthReport(
            @ToolParam(description = "宠物ID，必填") Long petId,
            @ToolParam(description = "会员ID，必填") Long memberId,
            @ToolParam(description = "报告类型：CHECKUP-体检，VACCINE-疫苗，CARE-养护方案，OTHER-其他，必填") String reportType,
            @ToolParam(description = "标题，必填") String title,
            @ToolParam(description = "报告内容") String content,
            @ToolParam(description = "医生姓名") String doctorName,
            @ToolParam(description = "诊断结果") String diagnosis,
            @ToolParam(description = "建议") String suggestion) {

        if (petId == null) return "新增失败：宠物ID(petId)为必填字段，请要求用户提供";
        if (memberId == null) return "新增失败：会员ID(memberId)为必填字段，请要求用户提供";
        if (reportType == null || reportType.isBlank()) return "新增失败：报告类型(reportType)为必填字段，可选值CHECKUP/VACCINE/CARE/OTHER，请要求用户提供";
        if (title == null || title.isBlank()) return "新增失败：标题(title)为必填字段，请要求用户提供";

        HealthReport report = new HealthReport();
        report.setPetId(petId);
        report.setMemberId(memberId);
        report.setReportType(reportType);
        report.setTitle(title);
        report.setCheckDate(LocalDate.now());
        if (content != null) report.setContent(content);
        if (doctorName != null) report.setDoctorName(doctorName);
        if (diagnosis != null) report.setDiagnosis(diagnosis);
        if (suggestion != null) report.setSuggestion(suggestion);

        healthReportMapper.insert(report);
        return ChartDataBuilder.wrapResultTable("新增健康报告结果",
                "ID", String.valueOf(report.getId()),
                "标题", report.getTitle(),
                "类型", reportTypeLabel(reportType));
    }

    @Tool(description = "更新健康报告。可更新类型、标题、内容、医生、诊断、建议")
    public String updateHealthReport(
            @ToolParam(description = "报告ID，必填") Long id,
            @ToolParam(description = "报告类型：CHECKUP/VACCINE/CARE/OTHER") String reportType,
            @ToolParam(description = "标题") String title,
            @ToolParam(description = "报告内容") String content,
            @ToolParam(description = "医生姓名") String doctorName,
            @ToolParam(description = "诊断结果") String diagnosis,
            @ToolParam(description = "建议") String suggestion) {

        HealthReport report = healthReportMapper.selectById(id);
        if (report == null) return "更新失败：健康报告不存在，请确认ID是否正确";
        if (reportType != null) report.setReportType(reportType);
        if (title != null) report.setTitle(title);
        if (content != null) report.setContent(content);
        if (doctorName != null) report.setDoctorName(doctorName);
        if (diagnosis != null) report.setDiagnosis(diagnosis);
        if (suggestion != null) report.setSuggestion(suggestion);
        healthReportMapper.updateById(report);
        return ChartDataBuilder.wrapResultTable("健康报告更新结果",
                "ID", String.valueOf(id),
                "标题", report.getTitle(),
                "状态", "更新成功");
    }

    @Tool(description = "删除健康报告，此操作不可逆！")
    public String deleteHealthReport(
            @ToolParam(description = "报告ID，必填") Long id) {

        if (id == null) return "删除失败：报告ID为必填字段";
        HealthReport report = healthReportMapper.selectById(id);
        if (report == null) return "删除失败：健康报告不存在，请确认ID是否正确";
        healthReportMapper.deleteById(id);
        return ChartDataBuilder.wrapResultTable("健康报告删除结果",
                "ID", String.valueOf(id),
                "标题", report.getTitle(),
                "操作", "已删除（不可逆）");
    }

    // ==================== 知识库 ====================

    @Tool(description = "查询知识库文档列表，支持按标题、分类筛选和分页。返回JSON表格数据。分类：BREED_CARE-品种养护，GROOMING-洗护规范，FOSTER-寄养指南，HEALTH-健康科普，NUTRITION-喂养营养，OTHER-其他")
    public String queryKnowledgeDocs(
            @ToolParam(description = "文档标题，支持模糊搜索") String title,
            @ToolParam(description = "文档分类：BREED_CARE/GROOMING/FOSTER/HEALTH/NUTRITION/OTHER") String category,
            @ToolParam(description = "页码，默认1") Integer page,
            @ToolParam(description = "每页数量，默认10") Integer size) {

        LambdaQueryWrapper<KnowledgeDoc> wrapper = new LambdaQueryWrapper<>();
        if (title != null && !title.isEmpty()) wrapper.like(KnowledgeDoc::getTitle, title);
        if (category != null && !category.isEmpty()) wrapper.eq(KnowledgeDoc::getCategory, category);
        wrapper.orderByDesc(KnowledgeDoc::getCreateTime);

        int p = page != null ? page : 1;
        int s = size != null ? size : 10;
        Page<KnowledgeDoc> result = knowledgeDocMapper.selectPage(new Page<>(p, s), wrapper);

        if (result.getRecords().isEmpty()) {
            return "未查询到知识库文档记录。";
        }

        ArrayNode rows = ChartDataBuilder.mapper().createArrayNode();
        for (KnowledgeDoc d : result.getRecords()) {
            ArrayNode row = ChartDataBuilder.mapper().createArrayNode();
            row.add(d.getId());
            row.add(d.getTitle());
            row.add(knowledgeCategoryLabel(d.getCategory()));
            row.add("COMPLETED".equals(d.getVectorStatus()) ? "已完成" : "未完成");
            row.add(d.getUploadTime() != null ? d.getUploadTime().toString() : "-");
            rows.add(row);
        }

        return ChartDataBuilder.wrapTable(
                "知识库文档列表（第" + p + "页，共" + result.getTotal() + "条）",
                new String[]{"ID", "标题", "分类", "向量化状态", "上传时间"},
                rows);
    }

    private String knowledgeCategoryLabel(String category) {
        if (category == null) return "未知";
        return switch (category) {
            case "BREED_CARE" -> "品种养护";
            case "GROOMING" -> "洗护规范";
            case "FOSTER" -> "寄养指南";
            case "HEALTH" -> "健康科普";
            case "NUTRITION" -> "喂养营养";
            default -> category;
        };
    }

    @Tool(description = "新增知识库文档，必要字段：标题(title)、分类(category)。必须由用户明确提供这些字段后再执行")
    public String addKnowledgeDoc(
            @ToolParam(description = "文档标题，必填") String title,
            @ToolParam(description = "文档分类：BREED_CARE/GROOMING/FOSTER/HEALTH/NUTRITION/OTHER，必填") String category,
            @ToolParam(description = "内容摘要") String contentSummary) {

        if (title == null || title.isBlank()) return "新增失败：标题(title)为必填字段，请要求用户提供";
        if (category == null || category.isBlank()) return "新增失败：分类(category)为必填字段，请要求用户提供";

        KnowledgeDoc doc = new KnowledgeDoc();
        doc.setTitle(title);
        doc.setCategory(category);
        doc.setVectorStatus("PENDING");
        doc.setStatus(1);
        if (contentSummary != null) doc.setContentSummary(contentSummary);

        knowledgeDocMapper.insert(doc);
        return ChartDataBuilder.wrapResultTable("新增知识库文档结果",
                "ID", String.valueOf(doc.getId()),
                "标题", doc.getTitle(),
                "分类", knowledgeCategoryLabel(category));
    }

    @Tool(description = "更新知识库文档。可更新标题、分类、内容摘要")
    public String updateKnowledgeDoc(
            @ToolParam(description = "文档ID，必填") Long id,
            @ToolParam(description = "文档标题") String title,
            @ToolParam(description = "文档分类：BREED_CARE/GROOMING/FOSTER/HEALTH/NUTRITION/OTHER") String category,
            @ToolParam(description = "内容摘要") String contentSummary) {

        KnowledgeDoc doc = knowledgeDocMapper.selectById(id);
        if (doc == null) return "更新失败：知识库文档不存在，请确认ID是否正确";
        if (title != null) doc.setTitle(title);
        if (category != null) doc.setCategory(category);
        if (contentSummary != null) doc.setContentSummary(contentSummary);
        knowledgeDocMapper.updateById(doc);
        return ChartDataBuilder.wrapResultTable("知识库文档更新结果",
                "ID", String.valueOf(id),
                "标题", doc.getTitle(),
                "状态", "更新成功");
    }

    @Tool(description = "删除知识库文档，此操作不可逆！")
    public String deleteKnowledgeDoc(
            @ToolParam(description = "文档ID，必填") Long id) {

        if (id == null) return "删除失败：文档ID为必填字段";
        KnowledgeDoc doc = knowledgeDocMapper.selectById(id);
        if (doc == null) return "删除失败：知识库文档不存在，请确认ID是否正确";
        knowledgeDocMapper.deleteById(id);
        return ChartDataBuilder.wrapResultTable("知识库文档删除结果",
                "ID", String.valueOf(id),
                "标题", doc.getTitle(),
                "操作", "已删除（不可逆）");
    }

    // ==================== 商品管理 ====================

    @Tool(description = "查询宠物用品商品列表，支持按名称、分类、状态筛选。返回JSON表格数据。状态：0-下架，1-上架")
    public String queryGoods(
            @ToolParam(description = "商品名称，支持模糊搜索") String name,
            @ToolParam(description = "商品分类名称") String categoryName,
            @ToolParam(description = "状态：0-下架，1-上架") Integer status) {

        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        if (name != null && !name.isEmpty()) wrapper.like(Goods::getName, name);
        if (categoryName != null && !categoryName.isEmpty()) wrapper.eq(Goods::getCategoryName, categoryName);
        if (status != null) wrapper.eq(Goods::getStatus, status);
        wrapper.orderByDesc(Goods::getSales);

        List<Goods> goods = goodsMapper.selectList(wrapper);
        if (goods.isEmpty()) {
            return "未查询到商品记录。";
        }

        ArrayNode rows = ChartDataBuilder.mapper().createArrayNode();
        for (Goods g : goods) {
            ArrayNode row = ChartDataBuilder.mapper().createArrayNode();
            row.add(g.getId());
            row.add(g.getName());
            row.add(g.getCategoryName() != null ? g.getCategoryName() : "未分类");
            row.add(g.getPrice() != null ? g.getPrice().doubleValue() : 0);
            row.add(g.getStock() != null ? g.getStock() : 0);
            row.add(g.getSales() != null ? g.getSales() : 0);
            row.add(g.getStatus() == 1 ? "上架" : "下架");
            rows.add(row);
        }

        return ChartDataBuilder.wrapTable(
                "商品列表（共" + goods.size() + "个）",
                new String[]{"ID", "名称", "分类", "价格(元)", "库存", "销量", "状态"},
                rows);
    }

    @Tool(description = "切换商品上架/下架状态。状态：0-下架，1-上架")
    public String toggleGoodsStatus(
            @ToolParam(description = "商品ID，必填") Long id,
            @ToolParam(description = "新状态：0-下架，1-上架，必填") Integer status) {

        Goods goods = goodsMapper.selectById(id);
        if (goods == null) {
            return "操作失败：商品不存在，请确认ID是否正确";
        }
        goods.setStatus(status);
        goodsMapper.updateById(goods);
        return ChartDataBuilder.wrapResultTable("商品状态切换结果",
                "ID", String.valueOf(id),
                "名称", goods.getName(),
                "新状态", status == 1 ? "上架" : "下架");
    }

    @Tool(description = "新增商品，必要字段：名称(name)、分类名称(categoryName)、价格(price)。必须由用户明确提供这些字段后再执行")
    public String addGoods(
            @ToolParam(description = "商品名称，必填") String name,
            @ToolParam(description = "商品分类名称，必填") String categoryName,
            @ToolParam(description = "价格(元)，必填") Double price,
            @ToolParam(description = "品牌") String brand,
            @ToolParam(description = "库存数量") Integer stock,
            @ToolParam(description = "商品描述") String description) {

        if (name == null || name.isBlank()) return "新增失败：名称(name)为必填字段，请要求用户提供";
        if (categoryName == null || categoryName.isBlank()) return "新增失败：分类名称(categoryName)为必填字段，请要求用户提供";
        if (price == null) return "新增失败：价格(price)为必填字段，请要求用户提供";

        Goods goods = new Goods();
        goods.setName(name);
        goods.setCategoryName(categoryName);
        goods.setPrice(BigDecimal.valueOf(price));
        goods.setStatus(1);
        goods.setSales(0);
        if (brand != null) goods.setBrand(brand);
        if (stock != null) goods.setStock(stock);
        if (description != null) goods.setDescription(description);

        goodsMapper.insert(goods);
        return ChartDataBuilder.wrapResultTable("新增商品结果",
                "ID", String.valueOf(goods.getId()),
                "名称", goods.getName(),
                "分类", categoryName,
                "价格", price + "元");
    }

    @Tool(description = "更新商品信息。可更新名称、分类、价格、品牌、库存、描述")
    public String updateGoods(
            @ToolParam(description = "商品ID，必填") Long id,
            @ToolParam(description = "商品名称") String name,
            @ToolParam(description = "商品分类名称") String categoryName,
            @ToolParam(description = "价格(元)") Double price,
            @ToolParam(description = "品牌") String brand,
            @ToolParam(description = "库存数量") Integer stock,
            @ToolParam(description = "商品描述") String description) {

        Goods goods = goodsMapper.selectById(id);
        if (goods == null) return "更新失败：商品不存在，请确认ID是否正确";
        if (name != null) goods.setName(name);
        if (categoryName != null) goods.setCategoryName(categoryName);
        if (price != null) goods.setPrice(BigDecimal.valueOf(price));
        if (brand != null) goods.setBrand(brand);
        if (stock != null) goods.setStock(stock);
        if (description != null) goods.setDescription(description);
        goodsMapper.updateById(goods);
        return ChartDataBuilder.wrapResultTable("商品信息更新结果",
                "ID", String.valueOf(id),
                "名称", goods.getName(),
                "状态", "更新成功");
    }

    @Tool(description = "删除商品，此操作不可逆！")
    public String deleteGoods(
            @ToolParam(description = "商品ID，必填") Long id) {

        if (id == null) return "删除失败：商品ID为必填字段";
        Goods goods = goodsMapper.selectById(id);
        if (goods == null) return "删除失败：商品不存在，请确认ID是否正确";
        goodsMapper.deleteById(id);
        return ChartDataBuilder.wrapResultTable("商品删除结果",
                "ID", String.valueOf(id),
                "名称", goods.getName(),
                "操作", "已删除（不可逆）");
    }
}