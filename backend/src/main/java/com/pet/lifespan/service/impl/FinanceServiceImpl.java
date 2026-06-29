package com.pet.lifespan.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pet.lifespan.entity.*;
import com.pet.lifespan.mapper.*;
import com.pet.lifespan.service.FinanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FinanceServiceImpl implements FinanceService {

    private final ServiceOrderMapper serviceOrderMapper;
    private final FosterOrderMapper fosterOrderMapper;
    private final GoodsOrderMapper goodsOrderMapper;
    private final MemberMapper memberMapper;

    @Override
    public Map<String, Object> getOverview() {
        Map<String, Object> data = new LinkedHashMap<>();

        // 总收入（已完成订单）
        BigDecimal serviceRevenue = sumServiceRevenue("COMPLETED");
        BigDecimal fosterRevenue = sumFosterRevenue("CHECKED_OUT");
        BigDecimal goodsRevenue = sumGoodsRevenue("COMPLETED");
        BigDecimal totalRevenue = serviceRevenue.add(fosterRevenue).add(goodsRevenue);

        // 今日收入
        LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        BigDecimal todayService = sumServiceRevenueAfter("COMPLETED", todayStart);
        BigDecimal todayFoster = sumFosterRevenueAfter("CHECKED_OUT", todayStart);
        BigDecimal todayGoods = sumGoodsRevenueAfter("COMPLETED", todayStart);
        BigDecimal todayRevenue = todayService.add(todayFoster).add(todayGoods);

        // 本月收入
        LocalDateTime monthStart = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        BigDecimal monthService = sumServiceRevenueAfter("COMPLETED", monthStart);
        BigDecimal monthFoster = sumFosterRevenueAfter("CHECKED_OUT", monthStart);
        BigDecimal monthGoods = sumGoodsRevenueAfter("COMPLETED", monthStart);
        BigDecimal monthRevenue = monthService.add(monthFoster).add(monthGoods);

        // 订单总数
        long totalOrders = serviceOrderMapper.selectCount(null)
                + fosterOrderMapper.selectCount(null)
                + goodsOrderMapper.selectCount(null);

        // 会员统计
        List<Member> members = memberMapper.selectList(null);
        BigDecimal totalConsumption = members.stream()
                .map(m -> m.getTotalConsumption() != null ? m.getTotalConsumption() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long memberCount = members.size();
        BigDecimal avgConsumption = memberCount > 0
                ? totalConsumption.divide(new BigDecimal(memberCount), 2, BigDecimal.ROUND_HALF_UP)
                : BigDecimal.ZERO;

        data.put("totalRevenue", totalRevenue);
        data.put("serviceRevenue", serviceRevenue);
        data.put("fosterRevenue", fosterRevenue);
        data.put("goodsRevenue", goodsRevenue);
        data.put("todayRevenue", todayRevenue);
        data.put("monthRevenue", monthRevenue);
        data.put("totalOrders", totalOrders);
        data.put("memberCount", memberCount);
        data.put("totalConsumption", totalConsumption);
        data.put("avgConsumption", avgConsumption);

        return data;
    }

    @Override
    public Map<String, Object> getMonthlyTrend() {
        Map<String, Object> data = new LinkedHashMap<>();
        List<String> months = new ArrayList<>();
        List<BigDecimal> values = new ArrayList<>();

        for (int i = 11; i >= 0; i--) {
            LocalDateTime monthStart = LocalDateTime.now().minusMonths(i).withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
            LocalDateTime monthEnd = monthStart.plusMonths(1);

            BigDecimal serviceRv = sumServiceRevenueBetween("COMPLETED", monthStart, monthEnd);
            BigDecimal fosterRv = sumFosterRevenueBetween("CHECKED_OUT", monthStart, monthEnd);
            BigDecimal goodsRv = sumGoodsRevenueBetween("COMPLETED", monthStart, monthEnd);

            months.add(monthStart.format(DateTimeFormatter.ofPattern("yyyy-MM")));
            values.add(serviceRv.add(fosterRv).add(goodsRv));
        }

        data.put("months", months);
        data.put("values", values);
        return data;
    }

    @Override
    public Map<String, Object> getCategoryRevenue() {
        Map<String, Object> data = new LinkedHashMap<>();

        BigDecimal serviceRevenue = sumServiceRevenue("COMPLETED");
        BigDecimal fosterRevenue = sumFosterRevenue("CHECKED_OUT");
        BigDecimal goodsRevenue = sumGoodsRevenue("COMPLETED");

        List<Map<String, Object>> categories = new ArrayList<>();
        categories.add(categoryItem("服务收入", serviceRevenue));
        categories.add(categoryItem("寄养收入", fosterRevenue));
        categories.add(categoryItem("商品收入", goodsRevenue));

        data.put("categories", categories);
        return data;
    }

    private BigDecimal sumServiceRevenue(String status) {
        return serviceOrderMapper.selectList(
                new LambdaQueryWrapper<ServiceOrder>().eq(ServiceOrder::getStatus, status))
                .stream()
                .map(o -> o.getActualAmount() != null ? o.getActualAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal sumFosterRevenue(String status) {
        return fosterOrderMapper.selectList(
                new LambdaQueryWrapper<FosterOrder>().eq(FosterOrder::getStatus, status))
                .stream()
                .map(o -> o.getActualAmount() != null ? o.getActualAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal sumGoodsRevenue(String status) {
        return goodsOrderMapper.selectList(
                new LambdaQueryWrapper<GoodsOrder>().eq(GoodsOrder::getStatus, status))
                .stream()
                .map(o -> o.getActualAmount() != null ? o.getActualAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal sumServiceRevenueAfter(String status, LocalDateTime after) {
        return serviceOrderMapper.selectList(
                new LambdaQueryWrapper<ServiceOrder>()
                        .eq(ServiceOrder::getStatus, status)
                        .ge(ServiceOrder::getUpdateTime, after))
                .stream()
                .map(o -> o.getActualAmount() != null ? o.getActualAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal sumFosterRevenueAfter(String status, LocalDateTime after) {
        return fosterOrderMapper.selectList(
                new LambdaQueryWrapper<FosterOrder>()
                        .eq(FosterOrder::getStatus, status)
                        .ge(FosterOrder::getUpdateTime, after))
                .stream()
                .map(o -> o.getActualAmount() != null ? o.getActualAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal sumGoodsRevenueAfter(String status, LocalDateTime after) {
        return goodsOrderMapper.selectList(
                new LambdaQueryWrapper<GoodsOrder>()
                        .eq(GoodsOrder::getStatus, status)
                        .ge(GoodsOrder::getUpdateTime, after))
                .stream()
                .map(o -> o.getActualAmount() != null ? o.getActualAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal sumServiceRevenueBetween(String status, LocalDateTime start, LocalDateTime end) {
        return serviceOrderMapper.selectList(
                new LambdaQueryWrapper<ServiceOrder>()
                        .eq(ServiceOrder::getStatus, status)
                        .ge(ServiceOrder::getUpdateTime, start)
                        .lt(ServiceOrder::getUpdateTime, end))
                .stream()
                .map(o -> o.getActualAmount() != null ? o.getActualAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal sumFosterRevenueBetween(String status, LocalDateTime start, LocalDateTime end) {
        return fosterOrderMapper.selectList(
                new LambdaQueryWrapper<FosterOrder>()
                        .eq(FosterOrder::getStatus, status)
                        .ge(FosterOrder::getUpdateTime, start)
                        .lt(FosterOrder::getUpdateTime, end))
                .stream()
                .map(o -> o.getActualAmount() != null ? o.getActualAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal sumGoodsRevenueBetween(String status, LocalDateTime start, LocalDateTime end) {
        return goodsOrderMapper.selectList(
                new LambdaQueryWrapper<GoodsOrder>()
                        .eq(GoodsOrder::getStatus, status)
                        .ge(GoodsOrder::getUpdateTime, start)
                        .lt(GoodsOrder::getUpdateTime, end))
                .stream()
                .map(o -> o.getActualAmount() != null ? o.getActualAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Map<String, Object> categoryItem(String name, BigDecimal value) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("name", name);
        item.put("value", value);
        return item;
    }
}