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
            createCategory("Books", "/imgs/aaa.png", 1),
            createCategory("Clothing", "/imgs/aaa.png", 2),
            createCategory("Electronics", "/imgs/aaa.png", 3),
            createCategory("Study Supplies", "/imgs/aaa.png", 4),
            createCategory("Daily Items", "/imgs/aaa.png", 5),
            createCategory("Sports", "/imgs/aaa.png", 6),
            createCategory("Digital Accessories", "/imgs/aaa.png", 7),
            createCategory("Other", "/imgs/aaa.png", 8)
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
            createItem("Used iPad Air 2 64GB", "Good condition, no scratches, works perfectly.", new BigDecimal("1200.00"), 3, "Like New", 1),
            createItem("Java Programming Book", "Used but in good condition, great for learning Java.", new BigDecimal("89.00"), 1, "Slightly Used", 1),
            createItem("Nike Running Shoes Size 42", "Worn only a few times, very comfortable.", new BigDecimal("699.00"), 6, "Like New", 1),
            createItem("Wireless Bluetooth Earbuds", "Good sound quality, battery lasts 4 hours.", new BigDecimal("299.00"), 7, "Slightly Used", 1),
            createItem("LED Desk Lamp", "Adjustable brightness, USB powered. Perfect for study.", new BigDecimal("159.00"), 4, "Good Condition", 0),
            createItem("Black Backpack", "Multiple compartments, waterproof material.", new BigDecimal("399.00"), 5, "Like New", 1)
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
