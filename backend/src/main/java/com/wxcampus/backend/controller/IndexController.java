package com.wxcampus.backend.controller;

import com.wxcampus.backend.dto.*;
import com.wxcampus.backend.service.IndexService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/index")
@RequiredArgsConstructor
public class IndexController {

    private final IndexService indexService;

    @GetMapping("/data")
    public ApiResponse<Map<String, Object>> getIndexData(@RequestParam Integer areaId) {
        try {
            Map<String, Object> data = indexService.getIndexData(areaId);
            return ApiResponse.success(data);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/items")
    public ApiResponse<List<ItemDTO>> getItems(
            @RequestParam Integer areaId,
            @RequestParam(required = false) String category) {
        return ApiResponse.success(indexService.getItems(areaId, category));
    }

    @GetMapping("/search-items")
    public ApiResponse<List<ItemDTO>> searchItems(
            @RequestParam Integer areaId,
            @RequestParam String keyword) {
        return ApiResponse.success(indexService.searchItems(areaId, keyword));
    }
}
