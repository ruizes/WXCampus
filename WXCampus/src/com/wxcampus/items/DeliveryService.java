package com.wxcampus.items;

import com.jfinal.plugin.activerecord.Db;
import com.jfinal.plugin.activerecord.Record;
import com.wxcampus.util.Util;

/**
 * 订单配送管理服务类
 * 实现订单状态更新逻辑
 * @author Potato
 *
 */
public class DeliveryService {
	
	/**
	 * 更新订单配送状态
	 * @param rid 订单ID
	 * @param deliveryState 配送状态：0=待接单，1=已接单，2=配送中，3=已送达
	 * @return 是否更新成功
	 */
	public boolean updateDeliveryState(int rid, int deliveryState) {
		// 检查配送状态是否合法
		if (deliveryState < 0 || deliveryState > 3) {
			return false;
		}
		
		// 更新订单配送状态
		int updateCount = Db.update("UPDATE trades SET deliveryState = ? WHERE rid = ?", deliveryState, rid);
		
		// 如果配送状态为已送达，更新订单完成时间
		if (deliveryState == 3) {
			Db.update("UPDATE trades SET finishedDate = ?, finishedTime = ? WHERE rid = ?", 
					Util.getDate(), Util.getTime(), rid);
		}
		
		return updateCount > 0;
	}
	
	/**
	 * 获取订单配送状态
	 * @param rid 订单ID
	 * @return 配送状态
	 */
	public int getDeliveryState(int rid) {
		Record record = Db.findFirst("SELECT deliveryState FROM trades WHERE rid = ?", rid);
		if (record != null) {
			return record.getInt("deliveryState");
		}
		return -1; // 订单不存在
	}
	
	/**
	 * 获取订单配送状态的中文描述
	 * @param deliveryState 配送状态
	 * @return 中文描述
	 */
	public String getDeliveryStateDesc(int deliveryState) {
		switch (deliveryState) {
		case 0:
			return "待接单";
		case 1:
			return "已接单";
		case 2:
			return "配送中";
		case 3:
			return "已送达";
		default:
			return "未知状态";
		}
	}
	
	/**
	 * 获取商家的所有订单，按配送状态分组
	 * @param sellerId 商家ID
	 * @return 订单列表
	 */
	public java.util.List<Record> getOrdersBySeller(int sellerId) {
		// 获取商家的所有订单，按rid分组
		String sql = "SELECT DISTINCT rid, state, deliveryState, addedDate, addedTime, customer, location "
				+ "FROM trades WHERE seller = ? ORDER BY addedDate DESC, addedTime DESC";
		
		java.util.List<Record> orders = Db.find(sql, sellerId);
		
		// 为每个订单添加商品信息和总金额
		for (Record order : orders) {
			int rid = order.getInt("rid");
			
			// 获取订单中的商品信息
			java.util.List<Record> items = Db.find(
					"SELECT b.iname, b.icon, a.price, a.orderNum "
					+ "FROM trades as a, items as b "
					+ "WHERE a.item = b.iid AND a.rid = ?", rid);
			
			// 计算订单总金额
			double totalAmount = 0;
			for (Record item : items) {
				totalAmount += item.getBigDecimal("price").doubleValue();
			}
			
			// 添加商品信息和总金额到订单记录
			order.set("items", items);
			order.set("totalAmount", totalAmount);
			order.set("deliveryStateDesc", getDeliveryStateDesc(order.getInt("deliveryState")));
		}
		
		return orders;
	}
	
	/**
	 * 获取用户的所有订单，包含配送状态
	 * @param userId 用户ID
	 * @return 订单列表
	 */
	public java.util.List<Record> getOrdersByUser(int userId) {
		// 获取用户的所有订单，按rid分组
		String sql = "SELECT DISTINCT rid, state, deliveryState, addedDate, addedTime, seller, location "
				+ "FROM trades WHERE customer = ? ORDER BY addedDate DESC, addedTime DESC";
		
		java.util.List<Record> orders = Db.find(sql, userId);
		
		// 为每个订单添加商品信息和总金额
		for (Record order : orders) {
			int rid = order.getInt("rid");
			
			// 获取订单中的商品信息
			java.util.List<Record> items = Db.find(
					"SELECT b.iname, b.icon, a.price, a.orderNum "
					+ "FROM trades as a, items as b "
					+ "WHERE a.item = b.iid AND a.rid = ?", rid);
			
			// 计算订单总金额
			double totalAmount = 0;
			for (Record item : items) {
				totalAmount += item.getBigDecimal("price").doubleValue();
			}
			
			// 添加商品信息和总金额到订单记录
			order.set("items", items);
			order.set("totalAmount", totalAmount);
			order.set("deliveryStateDesc", getDeliveryStateDesc(order.getInt("deliveryState")));
		}
		
		return orders;
	}
}