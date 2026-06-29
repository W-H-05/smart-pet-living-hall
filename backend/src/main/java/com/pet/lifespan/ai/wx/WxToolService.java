package com.pet.lifespan.ai.wx;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.pet.lifespan.ai.admin.ChartDataBuilder;
import com.pet.lifespan.entity.Goods;
import com.pet.lifespan.entity.KnowledgeDoc;
import com.pet.lifespan.entity.ServiceItem;
import com.pet.lifespan.mapper.GoodsMapper;
import com.pet.lifespan.mapper.KnowledgeDocMapper;
import com.pet.lifespan.mapper.ServiceItemMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 小程序端AI工具服务 - 仅包含查询类工具
 * 供小程序AI助手通过function calling调用，查询真实的服务/商品/知识库数据
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WxToolService {

    private final ServiceItemMapper serviceItemMapper;
    private final GoodsMapper goodsMapper;
    private final KnowledgeDocMapper knowledgeDocMapper;

    private static final Map<String, String> CATEGORY_NAME_MAP = new HashMap<>();
    static {
        CATEGORY_NAME_MAP.put("WASH", "洗护");
        CATEGORY_NAME_MAP.put("BEAUTY", "美容");
        CATEGORY_NAME_MAP.put("MEDICAL", "诊疗");
        CATEGORY_NAME_MAP.put("FOSTER", "寄养");
        CATEGORY_NAME_MAP.put("TRAINING", "训练");
    }

    /**
     * 推荐服务项目 - 返回服务卡片数据
     */
    @Tool(description = "查询并推荐服务项目。当用户提到洗护、美容、洗澡、寄养、医疗、训练、驱虫等服务需求时，必须调用此工具。返回服务卡片数据供用户查看。")
    public String recommendServices(
            @ToolParam(description = "服务分类：WASH-洗护，BEAUTY-美容，MEDICAL-诊疗，FOSTER-寄养，TRAINING-训练。可为空表示推荐全部") String category,
            @ToolParam(description = "推荐数量，默认3个") Integer limit) {

        LambdaQueryWrapper<ServiceItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ServiceItem::getStatus, 1);
        if (category != null && !category.isEmpty()) {
            wrapper.eq(ServiceItem::getCategory, category);
        }
        wrapper.orderByAsc(ServiceItem::getSortOrder);
        int size = (limit != null && limit > 0) ? Math.min(limit, 10) : 3;
        wrapper.last("LIMIT " + size);

        List<ServiceItem> items = serviceItemMapper.selectList(wrapper);
        if (items.isEmpty()) {
            return "当前没有可用的服务项目。";
        }

        ArrayNode cards = ChartDataBuilder.mapper().createArrayNode();
        for (ServiceItem s : items) {
            ObjectNode card = ChartDataBuilder.mapper().createObjectNode();
            card.put("id", s.getId());
            card.put("name", s.getName());
            card.put("category", CATEGORY_NAME_MAP.getOrDefault(s.getCategory(), s.getCategory()));
            card.put("price", s.getPrice() != null ? s.getPrice().doubleValue() : 0);
            card.put("duration", s.getDuration() != null ? s.getDuration() : 0);
            card.put("image", s.getImage() != null ? s.getImage() : "");
            card.put("description", s.getDescription() != null ? s.getDescription() : "");
            cards.add(card);
        }

        String title = "为您推荐以下服务";
        return ChartDataBuilder.wrapCards("service", title, cards);
    }

    /**
     * 推荐商品 - 返回商品卡片数据
     */
    @Tool(description = "查询并推荐宠物商品。当用户提到猫粮、狗粮、零食、玩具、用品、笼子、衣服等商品需求时，必须调用此工具。返回商品卡片数据供用户查看。")
    public String recommendGoods(
            @ToolParam(description = "商品名称关键词，支持模糊搜索（如：猫粮、狗粮、玩具等）。可为空") String keyword,
            @ToolParam(description = "商品分类名称。可为空表示推荐全部") String categoryName,
            @ToolParam(description = "推荐数量，默认3个") Integer limit) {

        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Goods::getStatus, 1);
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Goods::getName, keyword);
        }
        if (categoryName != null && !categoryName.isEmpty()) {
            wrapper.eq(Goods::getCategoryName, categoryName);
        }
        wrapper.orderByDesc(Goods::getSales);
        int size = (limit != null && limit > 0) ? Math.min(limit, 10) : 3;
        wrapper.last("LIMIT " + size);

        List<Goods> goods = goodsMapper.selectList(wrapper);
        if (goods.isEmpty()) {
            // 如果按关键词没找到，返回全部商品的前3个
            LambdaQueryWrapper<Goods> fallback = new LambdaQueryWrapper<>();
            fallback.eq(Goods::getStatus, 1);
            fallback.orderByDesc(Goods::getSales);
            fallback.last("LIMIT 3");
            goods = goodsMapper.selectList(fallback);
        }

        if (goods.isEmpty()) {
            return "当前没有可推荐的商品。";
        }

        ArrayNode cards = ChartDataBuilder.mapper().createArrayNode();
        for (Goods g : goods) {
            ObjectNode card = ChartDataBuilder.mapper().createObjectNode();
            card.put("id", g.getId());
            card.put("name", g.getName());
            card.put("brand", g.getBrand() != null ? g.getBrand() : "");
            card.put("price", g.getPrice() != null ? g.getPrice().doubleValue() : 0);
            card.put("originalPrice", g.getOriginalPrice() != null ? g.getOriginalPrice().doubleValue() : 0);
            card.put("sales", g.getSales() != null ? g.getSales() : 0);
            card.put("image", g.getMainImage() != null ? g.getMainImage() : "");
            card.put("description", g.getDescription() != null ? g.getDescription() : "");
            cards.add(card);
        }

        String title = "为您推荐以下商品";
        return ChartDataBuilder.wrapCards("goods", title, cards);
    }

    /**
     * 查询知识库 - 用于宠物养护知识问答
     */
    @Tool(description = "查询宠物养护知识库。根据关键词搜索相关的养护知识文档，返回知识内容供回答用户参考。")
    public String queryKnowledge(
            @ToolParam(description = "搜索关键词") String keyword) {

        if (keyword == null || keyword.trim().isEmpty()) {
            return "请提供搜索关键词。";
        }

        LambdaQueryWrapper<KnowledgeDoc> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(KnowledgeDoc::getStatus, 1);
        wrapper.and(w -> w.like(KnowledgeDoc::getTitle, keyword)
                .or().like(KnowledgeDoc::getContentSummary, keyword));
        wrapper.last("LIMIT 3");

        List<KnowledgeDoc> docs = knowledgeDocMapper.selectList(wrapper);
        if (docs.isEmpty()) {
            return "知识库中暂无与「" + keyword + "」相关的内容。";
        }

        StringBuilder sb = new StringBuilder();
        for (KnowledgeDoc doc : docs) {
            sb.append("【").append(doc.getTitle()).append("】\n");
            if (doc.getContentSummary() != null) {
                String content = doc.getContentSummary();
                if (content.length() > 500) {
                    content = content.substring(0, 500) + "...";
                }
                sb.append(content).append("\n\n");
            }
        }
        return sb.toString();
    }
}
