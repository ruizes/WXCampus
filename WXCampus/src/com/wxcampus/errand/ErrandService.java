package com.wxcampus.errand;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;

import com.jfinal.plugin.activerecord.Db;
import com.jfinal.plugin.activerecord.Record;
import com.wxcampus.user.User;
import com.wxcampus.util.Util;

public class ErrandService {
    
    public static final int STATE_PENDING = 0;
    public static final int STATE_ACCEPTED = 1;
    public static final int STATE_COMPLETED = 2;
    public static final int STATE_CANCELLED = 3;
    
    public static final String TYPE_EXPRESS = "取快递";
    public static final String TYPE_FOOD = "买饭";
    public static final String TYPE_OTHER = "其他";
    
    public static final int MIN_REWARD = 5;
    public static final int PENDING_HOURS = 2;
    
    public ErrandOrders createOrder(int publisherId, String type, String title, String description, 
            BigDecimal reward, String pickupLocation, String deliveryLocation, 
            String contactName, String contactTel, Double pickupLat, Double pickupLng,
            Double deliveryLat, Double deliveryLng) {
        
        if (reward.compareTo(new BigDecimal(MIN_REWARD)) < 0) {
            return null;
        }
        
        ErrandOrders order = new ErrandOrders();
        order.set("orderNo", Util.getTradeNo());
        order.set("publisher", publisherId);
        order.set("type", type);
        order.set("title", Util.filterUserInputContent(title));
        order.set("description", Util.filterUserInputContent(description));
        order.set("reward", reward);
        order.set("pickupLocation", Util.filterUserInputContent(pickupLocation));
        order.set("deliveryLocation", Util.filterUserInputContent(deliveryLocation));
        order.set("contactName", Util.filterUserInputContent(contactName));
        order.set("contactTel", contactTel);
        order.set("state", STATE_PENDING);
        order.set("addedDate", Util.getDate());
        order.set("addedTime", Util.getTime());
        order.set("reminderSent", 0);
        
        if (pickupLat != null) {
            order.set("pickupLat", pickupLat);
        }
        if (pickupLng != null) {
            order.set("pickupLng", pickupLng);
        }
        if (deliveryLat != null) {
            order.set("deliveryLat", deliveryLat);
        }
        if (deliveryLng != null) {
            order.set("deliveryLng", deliveryLng);
        }
        
        order.save();
        return order;
    }
    
    public ErrandOrders acceptOrder(int orderId, int receiverId) {
        ErrandOrders order = ErrandOrders.dao.findById(orderId);
        if (order == null || order.getInt("state") != STATE_PENDING) {
            return null;
        }
        
        order.set("receiver", receiverId);
        order.set("state", STATE_ACCEPTED);
        order.set("acceptedTime", new Timestamp(System.currentTimeMillis()));
        order.update();
        
        createReminder(orderId, "accepted", "您的跑腿订单已被接单，跑腿人员正在前往取货地点。");
        
        return order;
    }
    
    public ErrandOrders completeOrder(int orderId) {
        ErrandOrders order = ErrandOrders.dao.findById(orderId);
        if (order == null || order.getInt("state") != STATE_ACCEPTED) {
            return null;
        }
        
        order.set("state", STATE_COMPLETED);
        order.set("completedTime", new Timestamp(System.currentTimeMillis()));
        order.update();
        
        createReminder(orderId, "completed", "您的跑腿订单已完成，感谢使用本服务！");
        
        return order;
    }
    
    public ErrandOrders cancelOrder(int orderId, int userId) {
        ErrandOrders order = ErrandOrders.dao.findById(orderId);
        if (order == null) {
            return null;
        }
        
        int state = order.getInt("state");
        int publisherId = order.getInt("publisher");
        
        if (state != STATE_PENDING && state != STATE_ACCEPTED) {
            return null;
        }
        
        if (userId != publisherId && state == STATE_ACCEPTED) {
            return null;
        }
        
        order.set("state", STATE_CANCELLED);
        order.update();
        
        createReminder(orderId, "cancelled", "您的跑腿订单已取消。");
        
        return order;
    }
    
    public ErrandOrders updateReward(int orderId, BigDecimal newReward, int publisherId) {
        ErrandOrders order = ErrandOrders.dao.findById(orderId);
        if (order == null || order.getInt("state") != STATE_PENDING) {
            return null;
        }
        
        if (order.getInt("publisher") != publisherId) {
            return null;
        }
        
        if (newReward.compareTo(order.getBigDecimal("reward")) <= 0) {
            return null;
        }
        
        order.set("reward", newReward);
        order.set("reminderSent", 0);
        order.update();
        
        return order;
    }
    
    public List<Record> getPendingOrders(int areaId, int page, int pageSize) {
        String sql = "select e.*, u.name as publisherName, u.headicon as publisherIcon " +
                     "from errand_orders e " +
                     "left join user u on e.publisher = u.uid " +
                     "where e.state = ? " +
                     "order by e.addedDate desc, e.addedTime desc";
        return Db.paginate(page, pageSize, "select e.*, u.name as publisherName, u.headicon as publisherIcon", 
                           "from errand_orders e left join user u on e.publisher = u.uid where e.state = ? order by e.addedDate desc, e.addedTime desc", 
                           STATE_PENDING).getList();
    }
    
    public List<Record> getMyPublishedOrders(int userId, int page, int pageSize) {
        return Db.paginate(page, pageSize, 
                           "select e.*, u.name as receiverName, u.headicon as receiverIcon",
                           "from errand_orders e left join user u on e.receiver = u.uid " +
                           "where e.publisher = ? order by e.addedDate desc, e.addedTime desc", 
                           userId).getList();
    }
    
    public List<Record> getMyAcceptedOrders(int userId, int page, int pageSize) {
        return Db.paginate(page, pageSize,
                           "select e.*, u.name as publisherName, u.headicon as publisherIcon",
                           "from errand_orders e left join user u on e.publisher = u.uid " +
                           "where e.receiver = ? order by e.addedDate desc, e.addedTime desc", 
                           userId).getList();
    }
    
    public Record getOrderDetail(int orderId) {
        return Db.findFirst("select e.*, " +
                           "pu.name as publisherName, pu.headicon as publisherIcon, pu.tel as publisherTel, " +
                           "ru.name as receiverName, ru.headicon as receiverIcon, ru.tel as receiverTel " +
                           "from errand_orders e " +
                           "left join user pu on e.publisher = pu.uid " +
                           "left join user ru on e.receiver = ru.uid " +
                           "where e.eid = ?", orderId);
    }
    
    public List<ErrandTracks> getOrderTracks(int orderId) {
        return ErrandTracks.dao.find("select * from errand_tracks where orderId = ? order by addedDT", orderId);
    }
    
    public ErrandTracks addTrackPoint(int orderId, double latitude, double longitude) {
        ErrandOrders order = ErrandOrders.dao.findById(orderId);
        if (order == null || order.getInt("state") != STATE_ACCEPTED) {
            return null;
        }
        
        ErrandTracks track = new ErrandTracks();
        track.set("orderId", orderId);
        track.set("latitude", latitude);
        track.set("longitude", longitude);
        track.save();
        
        return track;
    }
    
    public List<ErrandReminders> getUnreadReminders(int userId) {
        return Db.find("select er.*, eo.publisher, eo.receiver " +
                       "from errand_reminders er " +
                       "join errand_orders eo on er.orderId = eo.eid " +
                       "where (eo.publisher = ? or eo.receiver = ?) and er.isRead = 0 " +
                       "order by er.addedDT desc", userId, userId);
    }
    
    public void markReminderAsRead(int reminderId) {
        ErrandReminders reminder = ErrandReminders.dao.findById(reminderId);
        if (reminder != null) {
            reminder.set("isRead", 1).update();
        }
    }
    
    private ErrandReminders createReminder(int orderId, String type, String content) {
        ErrandReminders reminder = new ErrandReminders();
        reminder.set("orderId", orderId);
        reminder.set("type", type);
        reminder.set("content", content);
        reminder.set("isRead", 0);
        reminder.save();
        return reminder;
    }
    
    public List<ErrandOrders> getOrdersNeedReminder() {
        String sql = "select * from errand_orders where state = ? and reminderSent = 0 " +
                    "and TIMESTAMPDIFF(HOUR, CONCAT(addedDate, ' ', addedTime), NOW()) >= ?";
        return ErrandOrders.dao.find(sql, STATE_PENDING, PENDING_HOURS);
    }
    
    public void markOrderReminderSent(int orderId) {
        ErrandOrders order = ErrandOrders.dao.findById(orderId);
        if (order != null) {
            order.set("reminderSent", 1).update();
            createReminder(orderId, "reminder", "您的跑腿订单已发布超过" + PENDING_HOURS + "小时仍未接单，建议适当提高赏金金额以吸引更多跑腿人员。");
        }
    }
}
