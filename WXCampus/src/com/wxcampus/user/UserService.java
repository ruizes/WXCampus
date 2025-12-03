package com.wxcampus.user;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import com.wxcampus.utils.DateUtils;
import com.wxcampus.items.Items;
import com.wxcampus.items.Trades;
import com.jfinal.plugin.activerecord.Record;

/**
 * 用户服务类，处理用户消费数据分析和商品推荐
 * @author Potato
 *
 */
public class UserService {

	/**
	 * 生成用户个性化消费报告
	 * @param uid 用户ID
	 * @return 消费报告数据
	 */
	public Record generateConsumptionReport(int uid) {
		Record report = new Record();
		
		// 获取用户基本信息
		User user = User.me.findById(uid);
		report.set("user", user);
		
		// 计算总消费金额和订单数量
		List<Trades> trades = Trades.dao.find("select * from trades where customer=? and state=2", uid);
		double totalConsumption = 0;
		int totalOrders = trades.size();
		for (Trades trade : trades) {
			totalConsumption += trade.getBigDecimal("price").doubleValue();
		}
		report.set("totalConsumption", totalConsumption);
		report.set("totalOrders", totalOrders);
		
		// 计算平均订单金额
		double averageOrderAmount = 0;
		if (totalOrders > 0) {
			averageOrderAmount = totalConsumption / totalOrders;
		}
		report.set("averageOrderAmount", averageOrderAmount);
		
		// 统计消费时间分布（按星期几）
		Map<String, Integer> consumptionTimeDistribution = new TreeMap<String, Integer>();
		consumptionTimeDistribution.put("星期一", 0);
		consumptionTimeDistribution.put("星期二", 0);
		consumptionTimeDistribution.put("星期三", 0);
		consumptionTimeDistribution.put("星期四", 0);
		consumptionTimeDistribution.put("星期五", 0);
		consumptionTimeDistribution.put("星期六", 0);
		consumptionTimeDistribution.put("星期日", 0);
		
		for (Trades trade : trades) {
				String addedDate = trade.getStr("addedDate");
				// 使用DateUtils工具类将日期转换为星期几
				String weekday = DateUtils.convertDateToWeekday(addedDate);
				consumptionTimeDistribution.put(weekday, consumptionTimeDistribution.get(weekday) + 1);
			}
		report.set("consumptionTimeDistribution", consumptionTimeDistribution);
		
		// 统计消费商品类别分布
		Map<String, Double> consumptionCategoryDistribution = new TreeMap<String, Double>();
		for (Trades trade : trades) {
			Items item = Items.dao.findById(trade.getInt("item"));
			if (item != null) {
				String category = item.getStr("category");
				if (consumptionCategoryDistribution.containsKey(category)) {
					consumptionCategoryDistribution.put(category, consumptionCategoryDistribution.get(category) + trade.getBigDecimal("price").doubleValue());
				} else {
					consumptionCategoryDistribution.put(category, trade.getBigDecimal("price").doubleValue());
				}
			}
		}
		report.set("consumptionCategoryDistribution", consumptionCategoryDistribution);
		
		return report;
	}
	
	/**
	 * 生成用户个性化商品推荐
	 * @param uid 用户ID
	 * @return 推荐商品列表
	 */
	public List<Items> generateProductRecommendations(int uid) {
		List<Items> recommendations = new ArrayList<Items>();
		
		// 基于用户历史消费记录推荐相似商品
		// 1. 获取用户最近购买的商品类别
		List<Trades> recentTrades = Trades.dao.find("select * from trades where customer=? and state=2 order by addedDate desc, addedTime desc limit 10", uid);
		Map<String, Integer> categoryCount = new TreeMap<String, Integer>();
		for (Trades trade : recentTrades) {
			Items item = Items.dao.findById(trade.getInt("item"));
			if (item != null) {
				String category = item.getStr("category");
				if (categoryCount.containsKey(category)) {
					categoryCount.put(category, categoryCount.get(category) + 1);
				} else {
					categoryCount.put(category, 1);
				}
			}
		}
		
		// 2. 获取用户最喜欢的商品类别（购买次数最多的类别）
		String favoriteCategory = "";
		int maxCount = 0;
		for (Map.Entry<String, Integer> entry : categoryCount.entrySet()) {
			if (entry.getValue() > maxCount) {
				maxCount = entry.getValue();
				favoriteCategory = entry.getKey();
			}
		}
		
		// 3. 推荐该类别中最受欢迎的商品（销量最高的商品）
		if (!favoriteCategory.isEmpty()) {
			// 获取该类别中销量最高的商品
			List<Record> topSellingItems = com.jfinal.plugin.activerecord.Db.find(
					"select i.*, sum(t.orderNum) as totalSales from items i join trades t on i.iid = t.item where i.category = ? and t.state = 2 group by i.iid order by totalSales desc limit 10",
					favoriteCategory);
			
			// 将Record转换为Items对象
			for (Record record : topSellingItems) {
				Items item = new Items();
				item.setAttrs(record.getColumns());
				recommendations.add(item);
			}
		}
		
		// 如果没有找到推荐商品，推荐所有类别中最受欢迎的商品
		if (recommendations.isEmpty()) {
			List<Record> topSellingItems = com.jfinal.plugin.activerecord.Db.find(
					"select i.*, sum(t.orderNum) as totalSales from items i join trades t on i.iid = t.item where t.state = 2 group by i.iid order by totalSales desc limit 10");
			
			for (Record record : topSellingItems) {
				Items item = new Items();
				item.setAttrs(record.getColumns());
				recommendations.add(item);
			}
		}
		
		return recommendations;
	}

}