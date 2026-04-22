package com.wxcampus.errand;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.jfinal.aop.Before;
import com.jfinal.aop.Clear;
import com.jfinal.core.Controller;
import com.jfinal.plugin.activerecord.Record;
import com.wxcampus.common.GlobalVar;
import com.wxcampus.common.NoUrlPara;
import com.wxcampus.common.OpenidInterceptor;
import com.wxcampus.user.User;
import com.wxcampus.user.UserInterceptor;
import com.wxcampus.util.Util;

@Before({OpenidInterceptor.class, UserInterceptor.class})
public class ErrandController extends Controller {
    
    private ErrandService errandService = new ErrandService();
    
    @Before(NoUrlPara.class)
    public void index() {
        User user = getSessionAttr(GlobalVar.WXUSER);
        setAttr("user", user);
        render("index.html");
    }
    
    public void publish() {
        render("publish.html");
    }
    
    public void submitOrder() {
        User user = getSessionAttr(GlobalVar.WXUSER);
        if (user == null) {
            renderHtml(Util.getJsonText("请先登录"));
            return;
        }
        
        String type = getPara("type");
        String title = getPara("title");
        String description = getPara("description");
        String rewardStr = getPara("reward");
        String pickupLocation = getPara("pickupLocation");
        String deliveryLocation = getPara("deliveryLocation");
        String contactName = getPara("contactName");
        String contactTel = getPara("contactTel");
        
        if (type == null || title == null || description == null || rewardStr == null ||
            pickupLocation == null || deliveryLocation == null || contactName == null || contactTel == null) {
            renderHtml(Util.getJsonText("请填写完整信息"));
            return;
        }
        
        BigDecimal reward;
        try {
            reward = new BigDecimal(rewardStr);
        } catch (NumberFormatException e) {
            renderHtml(Util.getJsonText("金额格式错误"));
            return;
        }
        
        Double pickupLat = getParaToDouble("pickupLat");
        Double pickupLng = getParaToDouble("pickupLng");
        Double deliveryLat = getParaToDouble("deliveryLat");
        Double deliveryLng = getParaToDouble("deliveryLng");
        
        ErrandOrders order = errandService.createOrder(
            user.getInt("uid"), type, title, description, reward,
            pickupLocation, deliveryLocation, contactName, contactTel,
            pickupLat, pickupLng, deliveryLat, deliveryLng
        );
        
        if (order == null) {
            renderHtml(Util.getJsonText("创建订单失败，最低赏金为" + ErrandService.MIN_REWARD + "元"));
            return;
        }
        
        setAttr("orderId", order.getInt("eid"));
        renderHtml(Util.getJsonText("OK"));
    }
    
    public void orders() {
        User user = getSessionAttr(GlobalVar.WXUSER);
        int page = getParaToInt(0, 1);
        int pageSize = 10;
        
        List<Record> publishedOrders = errandService.getMyPublishedOrders(user.getInt("uid"), page, pageSize);
        List<Record> acceptedOrders = errandService.getMyAcceptedOrders(user.getInt("uid"), page, pageSize);
        
        setAttr("publishedOrders", publishedOrders);
        setAttr("acceptedOrders", acceptedOrders);
        setAttr("page", page);
        render("orders.html");
    }
    
    public void orderDetail() {
        int orderId = getParaToInt(0);
        if (orderId == null) {
            redirect("/404/error");
            return;
        }
        
        Record order = errandService.getOrderDetail(orderId);
        if (order == null) {
            redirect("/404/error");
            return;
        }
        
        List<ErrandTracks> tracks = errandService.getOrderTracks(orderId);
        
        setAttr("order", order);
        setAttr("tracks", tracks);
        render("orderDetail.html");
    }
    
    public void acceptOrder() {
        User user = getSessionAttr(GlobalVar.WXUSER);
        int orderId = getParaToInt("orderId");
        
        if (orderId == null) {
            renderHtml(Util.getJsonText("参数错误"));
            return;
        }
        
        Record order = errandService.getOrderDetail(orderId);
        if (order != null && order.getInt("publisher") == user.getInt("uid")) {
            renderHtml(Util.getJsonText("不能接自己发布的订单"));
            return;
        }
        
        ErrandOrders result = errandService.acceptOrder(orderId, user.getInt("uid"));
        if (result == null) {
            renderHtml(Util.getJsonText("接单失败，订单可能已被接走或已取消"));
            return;
        }
        
        renderHtml(Util.getJsonText("OK"));
    }
    
    public void completeOrder() {
        User user = getSessionAttr(GlobalVar.WXUSER);
        int orderId = getParaToInt("orderId");
        
        if (orderId == null) {
            renderHtml(Util.getJsonText("参数错误"));
            return;
        }
        
        Record order = errandService.getOrderDetail(orderId);
        if (order != null && order.getInt("receiver") != user.getInt("uid")) {
            renderHtml(Util.getJsonText("只有接单者才能完成订单"));
            return;
        }
        
        ErrandOrders result = errandService.completeOrder(orderId);
        if (result == null) {
            renderHtml(Util.getJsonText("完成订单失败"));
            return;
        }
        
        renderHtml(Util.getJsonText("OK"));
    }
    
    public void cancelOrder() {
        User user = getSessionAttr(GlobalVar.WXUSER);
        int orderId = getParaToInt("orderId");
        
        if (orderId == null) {
            renderHtml(Util.getJsonText("参数错误"));
            return;
        }
        
        ErrandOrders result = errandService.cancelOrder(orderId, user.getInt("uid"));
        if (result == null) {
            renderHtml(Util.getJsonText("取消订单失败"));
            return;
        }
        
        renderHtml(Util.getJsonText("OK"));
    }
    
    public void updateReward() {
        User user = getSessionAttr(GlobalVar.WXUSER);
        int orderId = getParaToInt("orderId");
        String newRewardStr = getPara("newReward");
        
        if (orderId == null || newRewardStr == null) {
            renderHtml(Util.getJsonText("参数错误"));
            return;
        }
        
        BigDecimal newReward;
        try {
            newReward = new BigDecimal(newRewardStr);
        } catch (NumberFormatException e) {
            renderHtml(Util.getJsonText("金额格式错误"));
            return;
        }
        
        ErrandOrders result = errandService.updateReward(orderId, newReward, user.getInt("uid"));
        if (result == null) {
            renderHtml(Util.getJsonText("更新赏金失败，新赏金必须高于当前金额"));
            return;
        }
        
        renderHtml(Util.getJsonText("OK"));
    }
    
    public void pendingOrders() {
        int page = getParaToInt(0, 1);
        int pageSize = 10;
        int areaId = getSessionAttr("areaID", 1);
        
        List<Record> orders = errandService.getPendingOrders(areaId, page, pageSize);
        
        setAttr("orders", orders);
        setAttr("page", page);
        render("pendingOrders.html");
    }
    
    public void getPendingOrdersAjax() {
        int page = getParaToInt("page", 1);
        int pageSize = getParaToInt("pageSize", 10);
        int areaId = getSessionAttr("areaID", 1);
        
        List<Record> orders = errandService.getPendingOrders(areaId, page, pageSize);
        
        setAttr("orders", orders);
        renderJson();
    }
    
    public void addTrackPoint() {
        User user = getSessionAttr(GlobalVar.WXUSER);
        int orderId = getParaToInt("orderId");
        Double latitude = getParaToDouble("latitude");
        Double longitude = getParaToDouble("longitude");
        
        if (orderId == null || latitude == null || longitude == null) {
            renderHtml(Util.getJsonText("参数错误"));
            return;
        }
        
        Record order = errandService.getOrderDetail(orderId);
        if (order != null && order.getInt("receiver") != user.getInt("uid")) {
            renderHtml(Util.getJsonText("只有接单者才能更新位置"));
            return;
        }
        
        ErrandTracks result = errandService.addTrackPoint(orderId, latitude, longitude);
        if (result == null) {
            renderHtml(Util.getJsonText("添加轨迹点失败"));
            return;
        }
        
        renderHtml(Util.getJsonText("OK"));
    }
    
    public void getOrderTracksAjax() {
        int orderId = getParaToInt("orderId");
        
        if (orderId == null) {
            renderHtml(Util.getJsonText("参数错误"));
            return;
        }
        
        List<ErrandTracks> tracks = errandService.getOrderTracks(orderId);
        
        List<Record> trackRecords = new ArrayList<>();
        for (ErrandTracks track : tracks) {
            Record record = new Record();
            record.set("latitude", track.getBigDecimal("latitude").doubleValue());
            record.set("longitude", track.getBigDecimal("longitude").doubleValue());
            record.set("addedDT", track.get("addedDT"));
            trackRecords.add(record);
        }
        
        setAttr("tracks", trackRecords);
        renderJson();
    }
    
    public void getUnreadReminders() {
        User user = getSessionAttr(GlobalVar.WXUSER);
        List<ErrandReminders> reminders = errandService.getUnreadReminders(user.getInt("uid"));
        setAttr("reminders", reminders);
        renderJson();
    }
    
    public void markReminderRead() {
        int reminderId = getParaToInt("reminderId");
        if (reminderId != null) {
            errandService.markReminderAsRead(reminderId);
        }
        renderHtml(Util.getJsonText("OK"));
    }
}
