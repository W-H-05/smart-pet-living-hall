package com.pet.lifespan.ai.admin;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * 图表数据构建器 - 生成前端可解析的JSON图表数据
 * 格式：<!--CHART type="xxx"-->{"title":"...","data":...}<!--/CHART-->
 *
 * 关键：JSON使用紧凑格式（单行），避免模型在流式输出时破坏多行JSON的格式
 */
public class ChartDataBuilder {

    private static final ObjectMapper mapper = new ObjectMapper();

    public static String wrapChart(String chartType, ObjectNode chartData) {
        try {
            // 使用紧凑格式输出JSON，避免多行JSON在流式传输中被模型破坏
            String compactJson = mapper.writeValueAsString(chartData);
            return "<!--CHART type=\"" + chartType + "\"-->" + compactJson + "<!--/CHART-->";
        } catch (Exception e) {
            // 序列化失败时返回错误信息
            return "<!--CHART type=\"table\"-->{\"title\":\"数据加载异常\",\"columns\":[\"提示\"],\"rows\":[[\"图表数据生成失败\"]]}<!--/CHART-->";
        }
    }

    public static String wrapTable(String title, String[] columns, ArrayNode rows) {
        ObjectNode data = mapper.createObjectNode();
        data.put("title", title);
        ArrayNode cols = mapper.createArrayNode();
        for (String c : columns) cols.add(c);
        data.set("columns", cols);
        data.set("rows", rows);
        return wrapChart("table", data);
    }

    public static String wrapPieChart(String title, String nameKey, String valueKey, ArrayNode items) {
        ObjectNode data = mapper.createObjectNode();
        data.put("title", title);
        data.put("nameKey", nameKey);
        data.put("valueKey", valueKey);
        data.set("items", items);
        return wrapChart("pie", data);
    }

    public static String wrapBarChart(String title, String xKey, String yKey, ArrayNode items) {
        ObjectNode data = mapper.createObjectNode();
        data.put("title", title);
        data.put("xKey", xKey);
        data.put("yKey", yKey);
        data.set("items", items);
        return wrapChart("bar", data);
    }

    public static String wrapStatsCards(ArrayNode cards) {
        ObjectNode data = mapper.createObjectNode();
        data.put("title", "数据概览");
        data.set("cards", cards);
        return wrapChart("stats", data);
    }

    /**
     * 包装商品/服务卡片列表（小程序端专用）
     * @param cardType 卡片类型：service / goods
     * @param title 推荐标题
     * @param items 商品/服务信息列表
     */
    public static String wrapCards(String cardType, String title, ArrayNode items) {
        ObjectNode data = mapper.createObjectNode();
        data.put("cardType", cardType);
        data.put("title", title);
        data.set("items", items);
        return wrapChart("cards", data);
    }

    public static ObjectMapper mapper() {
        return mapper;
    }

    /**
     * 将操作结果转换为表格格式
     * @param title 表格标题
     * @param keyValues 偶数个字符串，依次为字段名、值
     */
    public static String wrapResultTable(String title, String... keyValues) {
        ArrayNode rows = mapper.createArrayNode();
        for (int i = 0; i < keyValues.length; i += 2) {
            ArrayNode row = mapper.createArrayNode();
            row.add(keyValues[i]);
            row.add(keyValues[i + 1]);
            rows.add(row);
        }
        return wrapTable(title, new String[]{"字段", "值"}, rows);
    }

    /**
     * 构建单行记录（用于singleRow的旧接口兼容）
     */
    public static ArrayNode singleRow(ObjectNode values) {
        ArrayNode rows = mapper.createArrayNode();
        rows.add(values);
        return rows;
    }
}