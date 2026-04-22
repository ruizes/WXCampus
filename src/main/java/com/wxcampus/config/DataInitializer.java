package com.wxcampus.config;

import com.wxcampus.entity.Category;
import com.wxcampus.entity.Item;
import com.wxcampus.repository.CategoryRepository;
import com.wxcampus.repository.ItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Override
    public void run(String... args) throws Exception {
        if (categoryRepository.count() == 0) {
            initCategories();
        }
        if (itemRepository.count() == 0) {
            initSampleItems();
        }
    }

    private void initCategories() {
        List<Category> categories = Arrays.asList(
            createCategory("二手书", "/imgs/aaa.png", 1),
            createCategory("服装", "/imgs/aaa.png", 2),
            createCategory("电子产品", "/imgs/aaa.png", 3),
            createCategory("学习用品", "/imgs/aaa.png", 4),
            createCategory("生活用品", "/imgs/aaa.png", 5),
            createCategory("运动用品", "/imgs/aaa.png", 6),
            createCategory("数码配件", "/imgs/aaa.png", 7),
            createCategory("其他", "/imgs/aaa.png", 8)
        );
        categoryRepository.saveAll(categories);
    }

    private Category createCategory(String name, String icon, int sort) {
        Category category = new Category();
        category.setName(name);
        category.setIcon(icon);
        category.setSort(sort);
        category.setStatus(1);
        category.setAddedDate(LocalDate.now());
        category.setAddedTime(LocalTime.now());
        return category;
    }

    private void initSampleItems() {
        List<Item> items = Arrays.asList(
            createItem("iPad Air 2 64GB 二手", "九成新，无划痕，功能完好，适合学习看视频", new BigDecimal("1200.00"), 3, "九成新", 1),
            createItem("Java编程思想 第四版", "经典编程书籍，适合学习Java，页面有些许笔记", new BigDecimal("89.00"), 1, "八成新", 1),
            createItem("Nike运动鞋 42码", "只穿过几次，非常舒适，适合跑步", new BigDecimal("699.00"), 6, "九成新", 1),
            createItem("无线蓝牙耳机", "音质不错，续航4小时，无损坏", new BigDecimal("299.00"), 7, "八成新", 1),
            createItem("LED护眼台灯", "可调节亮度，USB供电，适合学习使用", new BigDecimal("159.00"), 4, "全新", 0),
            createItem("黑色双肩背包", "多层设计，防水面料，适合通勤上学", new BigDecimal("399.00"), 5, "九成新", 1)
        );
        itemRepository.saveAll(items);
    }

    private Item createItem(String title, String description, BigDecimal price, int category, String condition, int isNegotiable) {
        Item item = new Item();
        item.setTitle(title);
        item.setDescription(description);
        item.setPrice(price);
        item.setCurrentPrice(price);
        item.setCategory(category);
        item.setImages("/imgs/aaa.png");
        item.setPublisher(1);
        item.setLocation(1);
        item.setCondition(condition);
        item.setIsNegotiable(isNegotiable);
        item.setStatus(1);
        item.setViewCount((int)(Math.random() * 50) + 5);
        item.setAddedDate(LocalDate.now());
        item.setAddedTime(LocalTime.now());
        return item;
    }
}
