package com.wxcampus.backend.controller;

import com.wxcampus.backend.dto.*;
import com.wxcampus.backend.entity.Areas;
import com.wxcampus.backend.service.IndexService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicController {

    private final IndexService indexService;

    @GetMapping("/cities")
    public ApiResponse<List<String>> getCities() {
        return ApiResponse.success(indexService.getCities());
    }

    @GetMapping("/colleges")
    public ApiResponse<List<String>> getColleges(@RequestParam String city) {
        return ApiResponse.success(indexService.getColleges(city));
    }

    @GetMapping("/buildings")
    public ApiResponse<List<BuildingDTO>> getBuildings(
            @RequestParam String city, 
            @RequestParam String college) {
        return ApiResponse.success(indexService.getBuildings(city, college));
    }

    @GetMapping("/search-college")
    public ApiResponse<List<CollegeDTO>> searchCollege(@RequestParam String keyword) {
        return ApiResponse.success(indexService.searchCollege(keyword));
    }

    @GetMapping("/search-city")
    public ApiResponse<List<CityDTO>> searchCity(@RequestParam String keyword) {
        return ApiResponse.success(indexService.searchCity(keyword));
    }

    @GetMapping("/promotions")
    public ApiResponse<List<com.wxcampus.backend.entity.Promotion>> getPromotions() {
        return ApiResponse.success(indexService.getPromotions());
    }
}
