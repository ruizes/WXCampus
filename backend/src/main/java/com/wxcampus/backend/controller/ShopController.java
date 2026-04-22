package com.wxcampus.backend.controller;

import com.wxcampus.backend.dto.*;
import com.wxcampus.backend.service.ShopService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/shop")
@RequiredArgsConstructor
public class ShopController {

    private final ShopService shopService;

    @PostMapping("/incart")
    public ApiResponse<Void> addToCart(
            @RequestHeader("X-User-Id") Integer userId,
            @RequestParam Integer iid,
            @RequestParam Integer type) {
        try {
            shopService.addToCart(userId, iid, type);
            return ApiResponse.success("操作成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/carts")
    public ApiResponse<CartDTO> getCart(
            @RequestHeader("X-User-Id") Integer userId,
            @RequestParam Integer areaId) {
        return ApiResponse.success(shopService.getCart(userId, areaId));
    }

    @PostMapping("/create-order")
    public ApiResponse<Map<String, Object>> createOrder(
            @RequestHeader("X-User-Id") Integer userId,
            @RequestBody CreateOrderRequest request) {
        try {
            Map<String, Object> result = shopService.createOrder(userId, request);
            return ApiResponse.success("订单创建成功", result);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/orders")
    public ApiResponse<List<OrderDTO>> getOrders(
            @RequestHeader("X-User-Id") Integer userId,
            @RequestParam(required = false) Integer state) {
        return ApiResponse.success(shopService.getUserOrders(userId, state));
    }

    @GetMapping("/orders/{rid}")
    public ApiResponse<OrderDTO> getOrderDetail(
            @PathVariable Integer rid) {
        return ApiResponse.success(shopService.getOrderDetail(rid));
    }

    @PostMapping("/pay-notify")
    public ApiResponse<Void> payNotify(
            @RequestBody Map<String, String> params) {
        try {
            String tradeNo = params.get("out_trade_no");
            String wxTradeNo = params.get("transaction_id");
            String timeEnd = params.get("time_end");
            
            shopService.handlePaymentSuccess(tradeNo, wxTradeNo, timeEnd);
            return ApiResponse.success("处理成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
