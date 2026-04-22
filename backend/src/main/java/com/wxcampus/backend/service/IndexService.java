package com.wxcampus.backend.service;

import com.wxcampus.backend.dto.*;
import com.wxcampus.backend.entity.*;
import com.wxcampus.backend.mq.*;
import com.wxcampus.backend.mq.producer.MessageProducer;
import com.wxcampus.backend.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class IndexService {

    private final AreasRepository areasRepository;
    private final ItemsRepository itemsRepository;
    private final ItemsOnSaleRepository itemsOnSaleRepository;
    private final ManagersRepository managersRepository;
    private final AdvertisementRepository advertisementRepository;
    private final PromotionRepository promotionRepository;
    private final AreasalesRepository areasalesRepository;

    public Map<String, Object> getIndexData(Integer areaId) {
        Map<String, Object> result = new HashMap<>();
        
        Areas area = areasRepository.findById(areaId)
            .orElseThrow(() -> new RuntimeException("区域不存在"));
        result.put("area", area);

        List<Advertisement> ads = advertisementRepository.findAllByOrderByAddedDateDescAddedTimeDesc();
        if (ads.size() > 4) {
            ads = ads.subList(0, 4);
        }
        result.put("advertisements", ads);

        Managers manager = managersRepository.findByLocationId(areaId).orElse(null);
        if (manager == null) {
            manager = new Managers();
            manager.setSay("本店暂未开张,尚无商品");
        }
        result.put("manager", manager);

        List<String> categories = itemsRepository.findDistinctCategories();
        result.put("categories", categories);

        return result;
    }

    public List<String> getCities() {
        return areasRepository.findDistinctCities();
    }

    public List<String> getColleges(String city) {
        return areasRepository.findDistinctCollegesByCity(city);
    }

    public List<BuildingDTO> getBuildings(String city, String college) {
        List<Areas> areas = areasRepository.findBuildingsByCityAndCollege(city, college);
        return areas.stream().map(a -> {
            BuildingDTO dto = new BuildingDTO();
            dto.setBuilding(a.getBuilding());
            dto.setState(a.getState());
            return dto;
        }).collect(Collectors.toList());
    }

    public List<ItemDTO> getItems(Integer areaId, String category) {
        List<ItemsOnSale> itemsOnSale;
        
        if (category != null && !category.isEmpty()) {
            itemsOnSale = itemsOnSaleRepository.findByLocationAndCategory(areaId, category);
        } else {
            itemsOnSale = itemsOnSaleRepository.findByLocationIdAndIsonsaleTrue(areaId);
        }

        String month = YearMonth.now().toString();
        return itemsOnSale.stream().map(ios -> {
            ItemDTO dto = new ItemDTO();
            Items item = itemsRepository.findById(ios.getItemId()).orElse(null);
            if (item != null) {
                dto.setIid(item.getIid());
                dto.setIname(item.getIname());
                dto.setIcon(item.getIcon());
                dto.setCategory(item.getCategory());
                dto.setRealPrice(item.getRealPrice());
                dto.setCost(item.getCost());
            }
            dto.setPrice(ios.getPrice());
            dto.setRestNum(ios.getRestNum());
            
            Areasales sales = areasalesRepository.findByItemAndLocationAndMonth(
                ios.getItemId(), areaId, month).orElse(null);
            dto.setSales(sales != null ? sales.getNum() : 3);
            
            return dto;
        }).collect(Collectors.toList());
    }

    public List<CollegeDTO> searchCollege(String keyword) {
        List<Areas> areas = areasRepository.searchByCollege(keyword);
        return areas.stream()
            .map(a -> {
                CollegeDTO dto = new CollegeDTO();
                dto.setCollege(a.getCollege());
                dto.setCity(a.getCity());
                return dto;
            })
            .distinct()
            .collect(Collectors.toList());
    }

    public List<CityDTO> searchCity(String keyword) {
        List<Areas> areas = areasRepository.searchByCity(keyword);
        return areas.stream()
            .map(a -> {
                CityDTO dto = new CityDTO();
                dto.setCity(a.getCity());
                return dto;
            })
            .distinct()
            .collect(Collectors.toList());
    }

    public List<ItemDTO> searchItems(Integer areaId, String keyword) {
        List<Items> items = itemsRepository.searchByName(keyword);
        return items.stream()
            .flatMap(item -> itemsOnSaleRepository
                .findByItemIdAndLocationIdAndIsonsaleTrue(item.getIid(), areaId)
                .stream()
                .map(ios -> {
                    ItemDTO dto = new ItemDTO();
                    dto.setIid(item.getIid());
                    dto.setIname(item.getIname());
                    dto.setIcon(item.getIcon());
                    dto.setCategory(item.getCategory());
                    dto.setPrice(ios.getPrice());
                    dto.setRestNum(ios.getRestNum());
                    return dto;
                }))
            .collect(Collectors.toList());
    }

    public List<Promotion> getPromotions() {
        return promotionRepository.findByIsshowTrueOrderByAddedDTDesc();
    }
}
