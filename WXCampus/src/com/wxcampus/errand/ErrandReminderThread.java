package com.wxcampus.errand;

import java.util.List;

public class ErrandReminderThread implements Runnable {
    
    private static final long CHECK_INTERVAL = 60 * 1000;
    private boolean running = true;
    private ErrandService errandService = new ErrandService();
    
    @Override
    public void run() {
        while (running) {
            try {
                checkPendingOrders();
                Thread.sleep(CHECK_INTERVAL);
            } catch (InterruptedException e) {
                e.printStackTrace();
                running = false;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    
    private void checkPendingOrders() {
        List<ErrandOrders> orders = errandService.getOrdersNeedReminder();
        for (ErrandOrders order : orders) {
            errandService.markOrderReminderSent(order.getInt("eid"));
        }
    }
    
    public void stop() {
        running = false;
    }
}
