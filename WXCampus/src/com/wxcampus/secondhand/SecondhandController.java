package com.wxcampus.secondhand;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.log4j.Logger;

import com.jfinal.aop.Before;
import com.jfinal.core.Controller;
import com.jfinal.plugin.activerecord.Db;
import com.jfinal.plugin.activerecord.Record;
import com.wxcampus.common.GlobalVar;
import com.wxcampus.common.NoUrlPara;
import com.wxcampus.common.OpenidInterceptor;
import com.wxcampus.index.Areas;
import com.wxcampus.user.User;
import com.wxcampus.user.UserInterceptor;
import com.wxcampus.util.Util;

@Before({OpenidInterceptor.class, UserInterceptor.class})
public class SecondhandController extends Controller{
	
	private Logger logger=Util.getLogger();
	
	@Before(NoUrlPara.class)
	public void index() {
		int areaID = getSessionAttr("areaID");
		if(areaID == 0) {
			areaID = 1;
		}
		
		List<SecondhandCategories> categoryList = SecondhandCategories.dao.find(
			"select * from secondhand_categories where status=1 order by sort asc"
		);
		setAttr("categoryList", categoryList);
		
		int page = getParaToInt(0, 1);
		int categoryId = getParaToInt("category", 0);
		
		String sql = "select a.*, b.name as categoryName, c.tel as publisherTel, c.name as publisherName, c.headicon as publisherHead " +
					 "from secondhand_items a " +
					 "left join secondhand_categories b on a.category = b.cid " +
					 "left join user c on a.publisher = c.uid " +
					 "where a.status=1 and a.location=? ";
		
		List<Object> params = new ArrayList<Object>();
		params.add(areaID);
		
		if(categoryId > 0) {
			sql += "and a.category=? ";
			params.add(categoryId);
		}
		
		sql += "order by a.addedDate desc, a.addedTime desc";
		
		List<Record> itemList = Db.find(sql, params.toArray());
		setAttr("itemList", itemList);
		setAttr("currentCategory", categoryId);
		setAttr("page", page);
		
		render("index.html");
	}
	
	public void categories() {
		List<SecondhandCategories> categoryList = SecondhandCategories.dao.find(
			"select * from secondhand_categories where status=1 order by sort asc"
		);
		setAttr("categoryList", categoryList);
		renderJson();
	}
	
	public void item() {
		int itemId = getParaToInt("id", 0);
		if(itemId <= 0) {
			redirect("/404/error?Msg=" + Util.getEncodeText("物品不存在"));
			return;
		}
		
		SecondhandItems item = SecondhandItems.dao.findById(itemId);
		if(item == null) {
			redirect("/404/error?Msg=" + Util.getEncodeText("物品不存在"));
			return;
		}
		
		item.set("viewCount", item.getInt("viewCount") + 1).update();
		
		User publisher = User.me.findById(item.getInt("publisher"));
		SecondhandCategories category = SecondhandCategories.dao.findById(item.getInt("category"));
		Areas area = Areas.dao.findById(item.getInt("location"));
		
		setAttr("item", item);
		setAttr("publisher", publisher);
		setAttr("category", category);
		setAttr("area", area);
		
		User currentUser = getSessionAttr(GlobalVar.WXUSER);
		setAttr("isOwner", currentUser.getInt("uid") == item.getInt("publisher"));
		
		List<SecondhandNegotiations> negotiations = SecondhandNegotiations.dao.find(
			"select n.*, u.name as buyerName, u.headicon as buyerHead " +
			"from secondhand_negotiations n " +
			"left join user u on n.buyerId = u.uid " +
			"where n.itemId=? and n.status=0 " +
			"order by n.addedDate desc, n.addedTime desc",
			itemId
		);
		setAttr("pendingNegotiations", negotiations);
		
		render("item_detail.html");
	}
	
	public void publish() {
		List<SecondhandCategories> categoryList = SecondhandCategories.dao.find(
			"select * from secondhand_categories where status=1 order by sort asc"
		);
		setAttr("categoryList", categoryList);
		
		render("publish.html");
	}
	
	public void doPublish() {
		User user = getSessionAttr(GlobalVar.WXUSER);
		int areaID = getSessionAttr("areaID");
		if(areaID == 0) {
			areaID = 1;
		}
		
		String title = getPara("title");
		String description = getPara("description");
		BigDecimal price = new BigDecimal(getPara("price", "0"));
		int category = getParaToInt("category", 0);
		String condition = getPara("condition", "轻微使用");
		boolean isNegotiable = getParaToBoolean("isNegotiable", true);
		
		if(title == null || title.trim().equals("")) {
			setAttr("errorMsg", "请输入物品标题");
			redirect("/secondhand/publish");
			return;
		}
		
		if(category <= 0) {
			setAttr("errorMsg", "请选择物品分类");
			redirect("/secondhand/publish");
			return;
		}
		
		SecondhandItems item = new SecondhandItems();
		item.set("title", Util.filterUserInputContent(title));
		item.set("description", Util.filterUserInputContent(description));
		item.set("price", price);
		item.set("currentPrice", price);
		item.set("category", category);
		item.set("condition", condition);
		item.set("isNegotiable", isNegotiable ? 1 : 0);
		item.set("status", 1);
		item.set("viewCount", 0);
		item.set("publisher", user.getInt("uid"));
		item.set("location", areaID);
		item.set("addedDate", Util.getDate());
		item.set("addedTime", Util.getTime());
		item.save();
		
		redirect("/secondhand/item?id=" + item.getInt("iid"));
	}
	
	public void myItems() {
		User user = getSessionAttr(GlobalVar.WXUSER);
		int status = getParaToInt("status", -1);
		
		String sql = "select a.*, b.name as categoryName " +
					 "from secondhand_items a " +
					 "left join secondhand_categories b on a.category = b.cid " +
					 "where a.publisher=? ";
		
		List<Object> params = new ArrayList<Object>();
		params.add(user.getInt("uid"));
		
		if(status >= 0) {
			sql += "and a.status=? ";
			params.add(status);
		}
		
		sql += "order by a.addedDate desc, a.addedTime desc";
		
		List<Record> itemList = Db.find(sql, params.toArray());
		setAttr("itemList", itemList);
		setAttr("currentStatus", status);
		
		render("my_items.html");
	}
	
	public void editItem() {
		int itemId = getParaToInt("id", 0);
		User user = getSessionAttr(GlobalVar.WXUSER);
		
		SecondhandItems item = SecondhandItems.dao.findById(itemId);
		if(item == null || item.getInt("publisher") != user.getInt("uid")) {
			redirect("/404/error?Msg=" + Util.getEncodeText("无权操作此物品"));
			return;
		}
		
		List<SecondhandCategories> categoryList = SecondhandCategories.dao.find(
			"select * from secondhand_categories where status=1 order by sort asc"
		);
		
		setAttr("item", item);
		setAttr("categoryList", categoryList);
		render("edit_item.html");
	}
	
	public void doEditItem() {
		int itemId = getParaToInt("id", 0);
		User user = getSessionAttr(GlobalVar.WXUSER);
		
		SecondhandItems item = SecondhandItems.dao.findById(itemId);
		if(item == null || item.getInt("publisher") != user.getInt("uid")) {
			redirect("/404/error?Msg=" + Util.getEncodeText("无权操作此物品"));
			return;
		}
		
		String title = getPara("title");
		String description = getPara("description");
		BigDecimal price = new BigDecimal(getPara("price", "0"));
		int category = getParaToInt("category", 0);
		String condition = getPara("condition", "轻微使用");
		boolean isNegotiable = getParaToBoolean("isNegotiable", true);
		int status = getParaToInt("status", 1);
		
		if(title != null && !title.trim().equals("")) {
			item.set("title", Util.filterUserInputContent(title));
		}
		if(description != null) {
			item.set("description", Util.filterUserInputContent(description));
		}
		item.set("price", price);
		item.set("currentPrice", price);
		if(category > 0) {
			item.set("category", category);
		}
		item.set("condition", condition);
		item.set("isNegotiable", isNegotiable ? 1 : 0);
		item.set("status", status);
		item.set("updatedDate", Util.getDate());
		item.set("updatedTime", Util.getTime());
		item.update();
		
		redirect("/secondhand/item?id=" + item.getInt("iid"));
	}
	
	public void negotiate() {
		int itemId = getParaToInt("itemId", 0);
		User user = getSessionAttr(GlobalVar.WXUSER);
		
		SecondhandItems item = SecondhandItems.dao.findById(itemId);
		if(item == null) {
			redirect("/404/error?Msg=" + Util.getEncodeText("物品不存在"));
			return;
		}
		
		if(item.getInt("publisher") == user.getInt("uid")) {
			redirect("/404/error?Msg=" + Util.getEncodeText("不能对自己的物品议价"));
			return;
		}
		
		if(item.getInt("status") != 1) {
			redirect("/404/error?Msg=" + Util.getEncodeText("该物品已售出或已下架"));
			return;
		}
		
		setAttr("item", item);
		render("negotiate.html");
	}
	
	public void doNegotiate() {
		int itemId = getParaToInt("itemId", 0);
		User user = getSessionAttr(GlobalVar.WXUSER);
		
		SecondhandItems item = SecondhandItems.dao.findById(itemId);
		if(item == null) {
			redirect("/404/error?Msg=" + Util.getEncodeText("物品不存在"));
			return;
		}
		
		if(item.getInt("publisher") == user.getInt("uid")) {
			redirect("/404/error?Msg=" + Util.getEncodeText("不能对自己的物品议价"));
			return;
		}
		
		BigDecimal offerPrice = new BigDecimal(getPara("offerPrice", "0"));
		String message = getPara("message", "");
		
		SecondhandNegotiations existing = SecondhandNegotiations.dao.findFirst(
			"select * from secondhand_negotiations where itemId=? and buyerId=? and status=0",
			itemId, user.getInt("uid")
		);
		
		if(existing != null) {
			redirect("/404/error?Msg=" + Util.getEncodeText("您已有待处理的议价请求"));
			return;
		}
		
		SecondhandNegotiations negotiation = new SecondhandNegotiations();
		negotiation.set("itemId", itemId);
		negotiation.set("buyerId", user.getInt("uid"));
		negotiation.set("sellerId", item.getInt("publisher"));
		negotiation.set("offerPrice", offerPrice);
		negotiation.set("originalPrice", item.getBigDecimal("price"));
		negotiation.set("status", 0);
		negotiation.set("message", Util.filterUserInputContent(message));
		negotiation.set("addedDate", Util.getDate());
		negotiation.set("addedTime", Util.getTime());
		negotiation.save();
		
		redirect("/secondhand/myNegotiations");
	}
	
	public void myNegotiations() {
		User user = getSessionAttr(GlobalVar.WXUSER);
		
		List<Record> asBuyer = Db.find(
			"select n.*, i.title as itemTitle, i.images as itemImage, i.status as itemStatus, " +
			"u.name as sellerName, u.headicon as sellerHead " +
			"from secondhand_negotiations n " +
			"left join secondhand_items i on n.itemId = i.iid " +
			"left join user u on n.sellerId = u.uid " +
			"where n.buyerId=? " +
			"order by n.addedDate desc, n.addedTime desc",
			user.getInt("uid")
		);
		
		List<Record> asSeller = Db.find(
			"select n.*, i.title as itemTitle, i.images as itemImage, i.status as itemStatus, " +
			"u.name as buyerName, u.headicon as buyerHead " +
			"from secondhand_negotiations n " +
			"left join secondhand_items i on n.itemId = i.iid " +
			"left join user u on n.buyerId = u.uid " +
			"where n.sellerId=? " +
			"order by n.addedDate desc, n.addedTime desc",
			user.getInt("uid")
		);
		
		setAttr("asBuyer", asBuyer);
		setAttr("asSeller", asSeller);
		render("my_negotiations.html");
	}
	
	public void handleNegotiation() {
		int negotiationId = getParaToInt("id", 0);
		int action = getParaToInt("action", 0);
		String reply = getPara("reply", "");
		User user = getSessionAttr(GlobalVar.WXUSER);
		
		SecondhandNegotiations negotiation = SecondhandNegotiations.dao.findById(negotiationId);
		if(negotiation == null || negotiation.getInt("sellerId") != user.getInt("uid")) {
			redirect("/404/error?Msg=" + Util.getEncodeText("无权操作此议价"));
			return;
		}
		
		if(negotiation.getInt("status") != 0) {
			redirect("/404/error?Msg=" + Util.getEncodeText("此议价已处理"));
			return;
		}
		
		SecondhandItems item = SecondhandItems.dao.findById(negotiation.getInt("itemId"));
		if(item == null || item.getInt("status") != 1) {
			redirect("/404/error?Msg=" + Util.getEncodeText("物品已售出或已下架"));
			return;
		}
		
		if(action == 1) {
			negotiation.set("status", 1);
		} else {
			negotiation.set("status", 2);
		}
		
		negotiation.set("replyMessage", Util.filterUserInputContent(reply));
		negotiation.set("replyDate", Util.getDate());
		negotiation.set("replyTime", Util.getTime());
		negotiation.update();
		
		redirect("/secondhand/myNegotiations");
	}
	
	public void createOrder() {
		int itemId = getParaToInt("itemId", 0);
		User user = getSessionAttr(GlobalVar.WXUSER);
		
		SecondhandItems item = SecondhandItems.dao.findById(itemId);
		if(item == null) {
			redirect("/404/error?Msg=" + Util.getEncodeText("物品不存在"));
			return;
		}
		
		if(item.getInt("publisher") == user.getInt("uid")) {
			redirect("/404/error?Msg=" + Util.getEncodeText("不能购买自己的物品"));
			return;
		}
		
		if(item.getInt("status") != 1) {
			redirect("/404/error?Msg=" + Util.getEncodeText("该物品已售出或已下架"));
			return;
		}
		
		int negotiationId = getParaToInt("negotiationId", 0);
		SecondhandNegotiations negotiation = null;
		BigDecimal finalPrice = item.getBigDecimal("currentPrice");
		
		if(negotiationId > 0) {
			negotiation = SecondhandNegotiations.dao.findById(negotiationId);
			if(negotiation != null && negotiation.getInt("buyerId") == user.getInt("uid") && negotiation.getInt("status") == 1) {
				finalPrice = negotiation.getBigDecimal("offerPrice");
			}
		}
		
		setAttr("item", item);
		setAttr("negotiation", negotiation);
		setAttr("finalPrice", finalPrice);
		render("create_order.html");
	}
	
	public void doCreateOrder() {
		int itemId = getParaToInt("itemId", 0);
		User user = getSessionAttr(GlobalVar.WXUSER);
		
		SecondhandItems item = SecondhandItems.dao.findById(itemId);
		if(item == null) {
			redirect("/404/error?Msg=" + Util.getEncodeText("物品不存在"));
			return;
		}
		
		if(item.getInt("publisher") == user.getInt("uid")) {
			redirect("/404/error?Msg=" + Util.getEncodeText("不能购买自己的物品"));
			return;
		}
		
		if(item.getInt("status") != 1) {
			redirect("/404/error?Msg=" + Util.getEncodeText("该物品已售出或已下架"));
			return;
		}
		
		int negotiationId = getParaToInt("negotiationId", 0);
		BigDecimal price = new BigDecimal(getPara("price", "0"));
		String contactWay = getPara("contactWay", "");
		String meetingPlace = getPara("meetingPlace", "");
		String buyerMessage = getPara("buyerMessage", "");
		
		SecondhandNegotiations negotiation = null;
		if(negotiationId > 0) {
			negotiation = SecondhandNegotiations.dao.findById(negotiationId);
		}
		
		item.set("status", 2).update();
		
		SecondhandOrders order = new SecondhandOrders();
		order.set("orderNo", Util.getTradeNo());
		order.set("itemId", itemId);
		order.set("buyerId", user.getInt("uid"));
		order.set("sellerId", item.getInt("publisher"));
		if(negotiationId > 0) {
			order.set("negotiationId", negotiationId);
		}
		order.set("itemName", item.getStr("title"));
		
		SecondhandOrders newOrder = new SecondhandOrders();
		newOrder.set("orderNo", Util.getTradeNo());
		newOrder.set("itemId", itemId);
		newOrder.set("buyerId", user.getInt("uid"));
		newOrder.set("sellerId", item.getInt("publisher"));
		newOrder.set("itemName", item.getStr("title"));
		newOrder.set("price", price);
		newOrder.set("location", item.getInt("location"));
		newOrder.set("contactWay", contactWay);
		newOrder.set("meetingPlace", meetingPlace);
		newOrder.set("buyerMessage", buyerMessage);
		newOrder.set("status", 0);
		newOrder.set("addedDate", Util.getDate());
		newOrder.set("addedTime", Util.getTime());
		newOrder.save();
		
		redirect("/secondhand/order?id=" + newOrder.getInt("oid"));
	}
	
	public void myOrders() {
		User user = getSessionAttr(GlobalVar.WXUSER);
		int status = getParaToInt("status", -1);
		
		String sql = "select o.*, i.images as itemImage, " +
					 "u1.name as buyerName, u1.tel as buyerTel, u1.headicon as buyerHead, " +
					 "u2.name as sellerName, u2.tel as sellerTel, u2.headicon as sellerHead " +
					 "from secondhand_orders o " +
					 "left join secondhand_items i on o.itemId = i.iid " +
					 "left join user u1 on o.buyerId = u1.uid " +
					 "left join user u2 on o.sellerId = u2.uid " +
					 "where (o.buyerId=? or o.sellerId=?) ";
		
		List<Object> params = new ArrayList<Object>();
		params.add(user.getInt("uid"));
		params.add(user.getInt("uid"));
		
		if(status >= 0) {
			sql += "and o.status=? ";
			params.add(status);
		}
		
		sql += "order by o.addedDate desc, o.addedTime desc";
		
		List<Record> orderList = Db.find(sql, params.toArray());
		
		List<Record> asBuyer = new ArrayList<Record>();
		List<Record> asSeller = new ArrayList<Record>();
		
		for(Record order : orderList) {
			if(order.getInt("buyerId") == user.getInt("uid")) {
				asBuyer.add(order);
			} else {
				asSeller.add(order);
			}
		}
		
		setAttr("asBuyer", asBuyer);
		setAttr("asSeller", asSeller);
		setAttr("currentStatus", status);
		
		render("my_orders.html");
	}
	
	public void orderDetail() {
		int orderId = getParaToInt("id", 0);
		User user = getSessionAttr(GlobalVar.WXUSER);
		
		SecondhandOrders order = SecondhandOrders.dao.findById(orderId);
		if(order == null) {
			redirect("/404/error?Msg=" + Util.getEncodeText("订单不存在"));
			return;
		}
		
		if(order.getInt("buyerId") != user.getInt("uid") && order.getInt("sellerId") != user.getInt("uid")) {
			redirect("/404/error?Msg=" + Util.getEncodeText("无权查看此订单"));
			return;
		}
		
		SecondhandItems item = SecondhandItems.dao.findById(order.getInt("itemId"));
		User buyer = User.me.findById(order.getInt("buyerId"));
		User seller = User.me.findById(order.getInt("sellerId"));
		
		setAttr("order", order);
		setAttr("item", item);
		setAttr("buyer", buyer);
		setAttr("seller", seller);
		setAttr("isBuyer", order.getInt("buyerId") == user.getInt("uid"));
		
		List<SecondhandMessages> messages = SecondhandMessages.dao.find(
			"select m.*, u.name as senderName, u.headicon as senderHead " +
			"from secondhand_messages m " +
			"left join user u on m.senderId = u.uid " +
			"where m.orderId=? " +
			"order by m.addedDate asc, m.addedTime asc",
			orderId
		);
		setAttr("messages", messages);
		
		render("order_detail.html");
	}
	
	public void sendMessage() {
		int orderId = getParaToInt("orderId", 0);
		User user = getSessionAttr(GlobalVar.WXUSER);
		
		SecondhandOrders order = SecondhandOrders.dao.findById(orderId);
		if(order == null) {
			renderJson();
			return;
		}
		
		if(order.getInt("buyerId") != user.getInt("uid") && order.getInt("sellerId") != user.getInt("uid")) {
			renderJson();
			return;
		}
		
		String content = getPara("content", "");
		if(content.trim().equals("")) {
			renderJson();
			return;
		}
		
		int receiverId;
		if(order.getInt("buyerId") == user.getInt("uid")) {
			receiverId = order.getInt("sellerId");
		} else {
			receiverId = order.getInt("buyerId");
		}
		
		SecondhandMessages message = new SecondhandMessages();
		message.set("orderId", orderId);
		message.set("senderId", user.getInt("uid"));
		message.set("receiverId", receiverId);
		message.set("content", Util.filterUserInputContent(content));
		message.set("type", 0);
		message.set("isRead", 0);
		message.set("addedDate", Util.getDate());
		message.set("addedTime", Util.getTime());
		message.save();
		
		renderJson();
	}
	
	public void updateOrderStatus() {
		int orderId = getParaToInt("orderId", 0);
		int newStatus = getParaToInt("status", 0);
		User user = getSessionAttr(GlobalVar.WXUSER);
		
		SecondhandOrders order = SecondhandOrders.dao.findById(orderId);
		if(order == null) {
			redirect("/404/error?Msg=" + Util.getEncodeText("订单不存在"));
			return;
		}
		
		boolean isBuyer = order.getInt("buyerId") == user.getInt("uid");
		boolean isSeller = order.getInt("sellerId") == user.getInt("uid");
		
		if(!isBuyer && !isSeller) {
			redirect("/404/error?Msg=" + Util.getEncodeText("无权操作此订单"));
			return;
		}
		
		if(isSeller && newStatus == 1) {
			order.set("confirmedDate", Util.getDate());
			order.set("confirmedTime", Util.getTime());
		} else if(isBuyer && newStatus == 2) {
			order.set("inspectedDate", Util.getDate());
			order.set("inspectedTime", Util.getTime());
		} else if(isBuyer && newStatus == 3) {
			order.set("completedDate", Util.getDate());
			order.set("completedTime", Util.getTime());
		} else if(newStatus == 4) {
			order.set("canceledDate", Util.getDate());
			order.set("canceledTime", Util.getTime());
			order.set("cancelReason", getPara("reason", ""));
		}
		
		order.set("status", newStatus).update();
		
		redirect("/secondhand/order?id=" + orderId);
	}
}
