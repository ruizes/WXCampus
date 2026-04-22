package com.wxcampus.backend.controller;

import com.wxcampus.backend.dto.*;
import com.wxcampus.backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@RequestBody LoginRequest request) {
        try {
            LoginResponse response = userService.login(request.getCode());
            return ApiResponse.success("登录成功", response);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/me")
    public ApiResponse<UserDTO> getCurrentUser(@RequestHeader("X-User-Id") Integer userId) {
        return ApiResponse.success(userService.getUserInfo(userId));
    }

    @PutMapping("/profile")
    public ApiResponse<UserDTO> updateProfile(
            @RequestHeader("X-User-Id") Integer userId,
            @RequestBody UpdateProfileRequest request) {
        try {
            UserDTO user = userService.updateProfile(userId, request);
            return ApiResponse.success("更新成功", user);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
class UserController {

    private final UserService userService;

    @PostMapping("/star/{itemId}")
    public ApiResponse<Void> addStar(
            @RequestHeader("X-User-Id") Integer userId,
            @PathVariable Integer itemId) {
        try {
            userService.addItemStar(userId, itemId);
            return ApiResponse.success("收藏成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @DeleteMapping("/star/{itemId}")
    public ApiResponse<Void> removeStar(
            @RequestHeader("X-User-Id") Integer userId,
            @PathVariable Integer itemId) {
        try {
            userService.removeItemStar(userId, itemId);
            return ApiResponse.success("取消收藏成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/stars")
    public ApiResponse<List<ItemDTO>> getStars(
            @RequestHeader("X-User-Id") Integer userId,
            @RequestParam Integer areaId) {
        return ApiResponse.success(userService.getItemStars(userId, areaId));
    }

    @PostMapping("/advice")
    public ApiResponse<Void> submitAdvice(
            @RequestHeader("X-User-Id") Integer userId,
            @RequestParam Integer areaId,
            @RequestParam String type,
            @RequestParam String content) {
        try {
            userService.submitAdvice(userId, areaId, type, content);
            return ApiResponse.success("提交成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/apply-shop")
    public ApiResponse<Void> applyForShop(
            @RequestBody Map<String, String> params) {
        try {
            userService.applyForShop(
                params.get("name"),
                params.get("tel"),
                params.get("city"),
                params.get("college"),
                params.get("building"),
                params.get("vcode")
            );
            return ApiResponse.success("申请成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
