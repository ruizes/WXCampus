package com.wxcampus.user;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.jfinal.plugin.activerecord.Db;
import com.jfinal.plugin.activerecord.Record;
import com.wxcampus.items.Items;
import com.wxcampus.items.Trades;
import com.wxcampus.util.Util;

/**
 * 用户消费数据分析服务类
 * 实现消费报告生成和商品推荐逻辑
 * 
 * @author AI Assistant
 */
public class UserAnalysisService {
    
    private UserController controller;
    private User user;
    
    public UserAnalysisService(UserController controller, User user) {
        this.controller = controller;
        this.user = user;
    }
    
    /**
     * 生成用户消费报告
     * 包括总消费金额、消费次数、最常购买商品、消费趋势等
     */
    public void generateConsumptionReport() {
        Map<String, Object> report = new HashMap<String, Object>();
        
        // 1. 总消费金额
        Record totalConsumption = Db.findFirst(
            "SELECT SUM(price) as total_amount, COUNT(DISTINCT rid) as order_count " +
            "FROM trades WHERE customer = ? AND state = 1", 
            user.getInt("uid")
        );
        
        BigDecimal totalAmount = totalConsumption != null && totalConsumption.getBigDecimal("total_amount") != null 
            ? totalConsumption.getBigDecimal("total_amount") : new BigDecimal(0);
        int orderCount = totalConsumption != null && totalConsumption.getInt("order_count") != null 
            ? totalConsumption.getInt("order_count") : 0;
        
        report.put("total_amount", totalAmount);
        report.put("order_count", orderCount);
        
        // 2. 最常购买的商品
        List<Record> topItems = Db.find(
            "SELECT a.iid, a.iname, a.icon, SUM(b.orderNum) as total_num, SUM(b.price) as total_spent " +
            "FROM items a JOIN trades b ON a.iid = b.item " +
            "WHERE b.customer = ? AND b.state = 1 " +
            "GROUP BY a.iid, a.iname, a.icon " +
            "ORDER BY total_num DESC LIMIT 5", 
            user.getInt("uid")
        );
        
        report.put("top_items", topItems);
        
        // 3. 消费趋势（最近7天）
        List<Record> consumptionTrend = new ArrayList<Record>();
        for (int i = 6; i >= 0; i--) {
            String date = Util.getDateBeforeDays(i);
            Record dayConsumption = Db.findFirst(
                "SELECT SUM(price) as day_amount, COUNT(DISTINCT rid) as day_orders " +
                "FROM trades WHERE customer = ? AND state = 1 AND addedDate = ?", 
                user.getInt("uid"), date
            );
            
            Record trendRecord = new Record();
            trendRecord.set("date", date);
            trendRecord.set("amount", dayConsumption != null && dayConsumption.getBigDecimal("day_amount") != null 
                ? dayConsumption.getBigDecimal("day_amount") : new BigDecimal(0));
            trendRecord.set("orders", dayConsumption != null && dayConsumption.getInt("day_orders") != null 
                ? dayConsumption.getInt("day_orders") : 0);
            
            consumptionTrend.add(trendRecord);
        }
        
        report.put("consumption_trend", consumptionTrend);
        
        // 4. 消费分类统计
        List<Record> categoryStats = Db.find(
            "SELECT a.category, SUM(b.price) as category_amount, COUNT(*) as category_count " +
            "FROM items a JOIN trades b ON a.iid = b.item " +
            "WHERE b.customer = ? AND b.state = 1 " +
            "GROUP BY a.category", 
            user.getInt("uid")
        );
        
        report.put("category_stats", categoryStats);
        
        controller.setAttr("consumption_report", report);
    }
    
    /**
     * 生成商品推荐
     * 基于用户的购买历史和偏好进行推荐
     */
    public void generateProductRecommendations() {
        List<Record> recommendations = new ArrayList<Record>();
        
        // 1. 基于用户购买历史的推荐（推荐同分类的热门商品）
        List<Record> userCategories = Db.find(
            "SELECT DISTINCT a.category " +
            "FROM items a JOIN trades b ON a.iid = b.item " +
            "WHERE b.customer = ? AND b.state = 1 " +
            "LIMIT 3", 
            user.getInt("uid")
        );
        
        for (Record category : userCategories) {
            String categoryName = category.getStr("category");
            List<Record> categoryRecommendations = Db.find(
                "SELECT a.iid, a.iname, a.icon, a.realPrice, b.restNum " +
                "FROM items a JOIN items_on_sale b ON a.iid = b.iid " +
                "WHERE a.category = ? AND b.isonsale = true AND b.location = ? " +
                "ORDER BY b.sales_volume DESC LIMIT 3", 
                categoryName, user.getInt("location")
            );
            
            recommendations.addAll(categoryRecommendations);
        }
        
        // 2. 基于用户收藏的推荐
        String favoriteItems = user.getStr("itemsStar");
        if (favoriteItems != null && !favoriteItems.isEmpty()) {
            String[] favoriteIds = favoriteItems.split(";").length > 0 ? favoriteItems.split(";").clone() : new String[0];
            for (String id : favoriteIds) {
                if (id.isEmpty()) continue;
                
                Record favoriteItem = Items.dao.findById(Integer.parseInt(id));
                if (favoriteItem != null) {
                    String category = favoriteItem.getStr("category");
                    List<Record> similarItems = Db.find(
                        "SELECT a.iid, a.iname, a.icon, a.realPrice, b.restNum " +
                        "FROM items a JOIN items_on_sale b ON a.iid = b.iid " +
                        "WHERE a.category = ? AND a.iid != ? AND b.isonsale = true AND b.location = ? " +
                        "ORDER BY b.sales_volume DESC LIMIT 2", 
                        category, id, user.getInt("location")
                    );
                    
                    recommendations.addAll(similarItems);
                }
            }
        }
        
        // 3. 全局热门商品推荐（如果用户没有足够的购买历史）
        if (recommendations.size() < 5) {
            List<Record> hotItems = Db.find(
                "SELECT a.iid, a.iname, a.icon, a.realPrice, b.restNum " +
                "FROM items a JOIN items_on_sale b ON a.iid = b.iid " +
                "WHERE b.isonsale = true AND b.location = ? " +
                "ORDER BY b.sales_volume DESC LIMIT 5", 
                user.getInt("location")
            );
            
            recommendations.addAll(hotItems);
        }
        
        // 去重
        Map<Integer, Record> uniqueRecommendations = new HashMap<Integer, Record>();
        for (Record item : recommendations) {
            uniqueRecommendations.put(item.getInt("iid"), item);
        }
        
        List<Record> finalRecommendations = new ArrayList<Record>(uniqueRecommendations.values());
        if (finalRecommendations.size() > 10) {
            finalRecommendations = finalRecommendations.subList(0, 10);
        }
        
        controller.setAttr("product_recommendations", finalRecommendations);
    }
}