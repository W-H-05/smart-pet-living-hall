package com.pet.lifespan.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.lifespan.common.BusinessException;
import com.pet.lifespan.common.ResultCode;
import com.pet.lifespan.dto.GoodsOrderDTO;
import com.pet.lifespan.dto.GoodsOrderQueryDTO;
import com.pet.lifespan.entity.*;
import com.pet.lifespan.mapper.*;
import com.pet.lifespan.service.GoodsOrderService;
import com.pet.lifespan.vo.GoodsOrderItemVO;
import com.pet.lifespan.vo.GoodsOrderVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GoodsOrderServiceImpl implements GoodsOrderService {

    private final GoodsOrderMapper orderMapper;
    private final GoodsOrderItemMapper orderItemMapper;
    private final GoodsMapper goodsMapper;
    private final MemberMapper memberMapper;

    @Override
    public Page<GoodsOrderVO> page(GoodsOrderQueryDTO query) {
        LambdaQueryWrapper<GoodsOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(query.getOrderNo()), GoodsOrder::getOrderNo, query.getOrderNo());
        wrapper.eq(query.getMemberId() != null, GoodsOrder::getMemberId, query.getMemberId());
        wrapper.eq(StringUtils.hasText(query.getStatus()), GoodsOrder::getStatus, query.getStatus());
        wrapper.orderByDesc(GoodsOrder::getCreateTime);

        Page<GoodsOrder> page = orderMapper.selectPage(new Page<>(query.getPage(), query.getSize()), wrapper);
        List<Long> memberIds = page.getRecords().stream().map(GoodsOrder::getMemberId).filter(java.util.Objects::nonNull).distinct().toList();
        Map<Long, String> memberNameMap = memberIds.isEmpty() ? Map.of() : memberMapper.selectBatchIds(memberIds).stream()
                .collect(Collectors.toMap(Member::getId, m -> StringUtils.hasText(m.getRealName()) ? m.getRealName() : m.getNickname()));

        List<GoodsOrderVO> voList = page.getRecords().stream().map(entity -> {
            GoodsOrderVO vo = new GoodsOrderVO();
            BeanUtils.copyProperties(entity, vo);
            vo.setMemberName(memberNameMap.getOrDefault(entity.getMemberId(), ""));
            return vo;
        }).toList();

        Page<GoodsOrderVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public GoodsOrderVO getById(Long id) {
        GoodsOrder entity = orderMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "订单不存在");
        }
        return enrichVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GoodsOrderVO create(GoodsOrderDTO dto) {
        if (dto.getItems() == null || dto.getItems().isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "订单商品不能为空");
        }

        String orderNo = generateOrderNo("GO");
        BigDecimal totalAmount = BigDecimal.ZERO;

        GoodsOrder order = new GoodsOrder();
        BeanUtils.copyProperties(dto, order);
        order.setOrderNo(orderNo);
        order.setStatus("PENDING");

        List<GoodsOrderItem> orderItems = new ArrayList<>();
        for (GoodsOrderDTO.OrderItem item : dto.getItems()) {
            Goods goods = goodsMapper.selectById(item.getGoodsId());
            if (goods == null) {
                throw new BusinessException(ResultCode.DATA_NOT_FOUND, "商品不存在: " + item.getGoodsId());
            }
            if (goods.getStatus() != 1) {
                throw new BusinessException(ResultCode.STATUS_ERROR, "商品已下架: " + goods.getName());
            }
            if (goods.getStock() < item.getQuantity()) {
                throw new BusinessException(ResultCode.BUSINESS_ERROR, "商品库存不足: " + goods.getName());
            }

            BigDecimal subtotal = goods.getPrice().multiply(new BigDecimal(item.getQuantity()));
            totalAmount = totalAmount.add(subtotal);

            GoodsOrderItem orderItem = new GoodsOrderItem();
            orderItem.setOrderNo(orderNo);
            orderItem.setGoodsId(goods.getId());
            orderItem.setGoodsName(goods.getName());
            orderItem.setGoodsImage(goods.getMainImage());
            orderItem.setPrice(goods.getPrice());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setSubtotal(subtotal);
            orderItems.add(orderItem);

            // 扣减库存
            goods.setStock(goods.getStock() - item.getQuantity());
            goods.setSales(goods.getSales() + item.getQuantity());
            goodsMapper.updateById(goods);
        }

        order.setTotalAmount(totalAmount);
        order.setActualAmount(dto.getActualAmount() != null ? dto.getActualAmount() : totalAmount);
        order.setDiscountAmount(dto.getDiscountAmount() != null ? dto.getDiscountAmount() : BigDecimal.ZERO);
        orderMapper.insert(order);

        for (GoodsOrderItem item : orderItems) {
            item.setOrderId(order.getId());
            orderItemMapper.insert(item);
        }

        return getById(order.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, String status) {
        GoodsOrder entity = orderMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "订单不存在");
        }
        entity.setStatus(status);
        if ("COMPLETED".equals(status)) {
            entity.setCompleteTime(LocalDateTime.now());
            entity.setPayTime(LocalDateTime.now());
            // 更新会员消费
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
    public void deliver(Long id, String expressCompany, String expressNo) {
        GoodsOrder entity = orderMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "订单不存在");
        }
        if (!"PAID".equals(entity.getStatus())) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR, "仅已支付订单可发货");
        }
        entity.setStatus("DELIVERED");
        entity.setExpressCompany(expressCompany);
        entity.setExpressNo(expressNo);
        entity.setDeliverTime(LocalDateTime.now());
        orderMapper.updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long id, String reason) {
        GoodsOrder entity = orderMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "订单不存在");
        }
        if ("DELIVERED".equals(entity.getStatus()) || "RECEIVED".equals(entity.getStatus())
                || "COMPLETED".equals(entity.getStatus())) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR, "已发货/收货/完成的订单不能取消");
        }
        // 归还库存
        LambdaQueryWrapper<GoodsOrderItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(GoodsOrderItem::getOrderId, entity.getId());
        List<GoodsOrderItem> items = orderItemMapper.selectList(itemWrapper);
        for (GoodsOrderItem item : items) {
            Goods goods = goodsMapper.selectById(item.getGoodsId());
            if (goods != null) {
                goods.setStock(goods.getStock() + item.getQuantity());
                goods.setSales(Math.max(0, goods.getSales() - item.getQuantity()));
                goodsMapper.updateById(goods);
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

    private GoodsOrderVO enrichVO(GoodsOrder entity) {
        GoodsOrderVO vo = new GoodsOrderVO();
        BeanUtils.copyProperties(entity, vo);
        Member member = memberMapper.selectById(entity.getMemberId());
        if (member != null) {
            vo.setMemberName(StringUtils.hasText(member.getRealName()) ? member.getRealName() : member.getNickname());
        }

        // 加载订单明细
        LambdaQueryWrapper<GoodsOrderItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(GoodsOrderItem::getOrderId, entity.getId());
        List<GoodsOrderItem> items = orderItemMapper.selectList(itemWrapper);
        List<GoodsOrderItemVO> itemVOs = items.stream().map(item -> {
            GoodsOrderItemVO itemVO = new GoodsOrderItemVO();
            BeanUtils.copyProperties(item, itemVO);
            return itemVO;
        }).toList();
        vo.setItems(itemVOs);

        return vo;
    }
}