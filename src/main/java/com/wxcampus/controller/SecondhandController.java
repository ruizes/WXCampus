package com.wxcampus.controller;

import com.wxcampus.entity.Category;
import com.wxcampus.entity.Item;
import com.wxcampus.entity.Negotiation;
import com.wxcampus.entity.Order;
import com.wxcampus.entity.Message;
import com.wxcampus.service.SecondhandService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/secondhand")
public class SecondhandController {

    @Autowired
    private SecondhandService secondhandService;

    private final Integer CURRENT_USER_ID = 1;

    @GetMapping("")
    public String index(@RequestParam(value = "category", required = false) Integer categoryId, Model model) {
        List<Category> categories = secondhandService.getAllActiveCategories();
        List<Item> items = secondhandService.getActiveItems(categoryId);
        
        model.addAttribute("categoryList", categories);
        model.addAttribute("itemList", items);
        model.addAttribute("currentCategory", categoryId != null ? categoryId : 0);
        
        return "secondhand/index";
    }

    @GetMapping("/item")
    public String itemDetail(@RequestParam("id") Integer itemId, Model model) {
        Optional<Item> itemOpt = secondhandService.getItemById(itemId);
        
        if (!itemOpt.isPresent()) {
            return "redirect:/secondhand";
        }
        
        Item item = itemOpt.get();
        
        Optional<Category> categoryOpt = secondhandService.getCategoryById(item.getCategory());
        List<Negotiation> pendingNegotiations = secondhandService.getPendingNegotiationsForItem(itemId);
        
        model.addAttribute("item", item);
        model.addAttribute("category", categoryOpt.orElse(null));
        model.addAttribute("isOwner", item.getPublisher().equals(CURRENT_USER_ID));
        model.addAttribute("pendingNegotiations", pendingNegotiations);
        
        return "secondhand/item_detail";
    }

    @GetMapping("/publish")
    public String publishForm(Model model) {
        List<Category> categories = secondhandService.getAllActiveCategories();
        model.addAttribute("categoryList", categories);
        return "secondhand/publish";
    }

    @PostMapping("/doPublish")
    public String doPublish(@ModelAttribute Item item) {
        item.setPublisher(CURRENT_USER_ID);
        item.setLocation(1);
        secondhandService.publishItem(item);
        return "redirect:/secondhand/item?id=" + item.getIid();
    }

    @GetMapping("/myItems")
    public String myItems(@RequestParam(value = "status", required = false) Integer status, Model model) {
        List<Item> items = secondhandService.getMyItems(CURRENT_USER_ID, status);
        model.addAttribute("itemList", items);
        model.addAttribute("currentStatus", status != null ? status : -1);
        return "secondhand/my_items";
    }

    @GetMapping("/editItem")
    public String editItemForm(@RequestParam("id") Integer itemId, Model model) {
        Optional<Item> itemOpt = secondhandService.getItemById(itemId);
        
        if (!itemOpt.isPresent()) {
            return "redirect:/secondhand/myItems";
        }
        
        Item item = itemOpt.get();
        if (!item.getPublisher().equals(CURRENT_USER_ID)) {
            return "redirect:/secondhand/myItems";
        }
        
        List<Category> categories = secondhandService.getAllActiveCategories();
        model.addAttribute("item", item);
        model.addAttribute("categoryList", categories);
        
        return "secondhand/edit_item";
    }

    @PostMapping("/doEditItem")
    public String doEditItem(@RequestParam("id") Integer itemId, @ModelAttribute Item item) {
        Optional<Item> existingItemOpt = secondhandService.getItemById(itemId);
        
        if (!existingItemOpt.isPresent()) {
            return "redirect:/secondhand/myItems";
        }
        
        Item existingItem = existingItemOpt.get();
        if (!existingItem.getPublisher().equals(CURRENT_USER_ID)) {
            return "redirect:/secondhand/myItems";
        }
        
        if (item.getTitle() != null) {
            existingItem.setTitle(item.getTitle());
        }
        if (item.getDescription() != null) {
            existingItem.setDescription(item.getDescription());
        }
        if (item.getPrice() != null) {
            existingItem.setPrice(item.getPrice());
            existingItem.setCurrentPrice(item.getPrice());
        }
        if (item.getCategory() != null) {
            existingItem.setCategory(item.getCategory());
        }
        if (item.getCondition() != null) {
            existingItem.setCondition(item.getCondition());
        }
        if (item.getIsNegotiable() != null) {
            existingItem.setIsNegotiable(item.getIsNegotiable());
        }
        if (item.getStatus() != null) {
            existingItem.setStatus(item.getStatus());
        }
        
        secondhandService.updateItem(existingItem);
        
        return "redirect:/secondhand/item?id=" + itemId;
    }

    @GetMapping("/negotiate")
    public String negotiateForm(@RequestParam("itemId") Integer itemId, Model model) {
        Optional<Item> itemOpt = secondhandService.getItemById(itemId);
        
        if (!itemOpt.isPresent()) {
            return "redirect:/secondhand";
        }
        
        model.addAttribute("item", itemOpt.get());
        return "secondhand/negotiate";
    }

    @PostMapping("/doNegotiate")
    public String doNegotiate(@RequestParam("itemId") Integer itemId,
                               @RequestParam("offerPrice") BigDecimal offerPrice,
                               @RequestParam(value = "message", required = false) String message) {
        secondhandService.createNegotiation(itemId, CURRENT_USER_ID, offerPrice, message);
        return "redirect:/secondhand/myNegotiations";
    }

    @GetMapping("/myNegotiations")
    public String myNegotiations(Model model) {
        List<Negotiation> asBuyer = secondhandService.getMyNegotiationsAsBuyer(CURRENT_USER_ID);
        List<Negotiation> asSeller = secondhandService.getMyNegotiationsAsSeller(CURRENT_USER_ID);
        
        model.addAttribute("asBuyer", asBuyer);
        model.addAttribute("asSeller", asSeller);
        
        return "secondhand/my_negotiations";
    }

    @GetMapping("/handleNegotiation")
    public String handleNegotiation(@RequestParam("id") Integer negotiationId,
                                     @RequestParam("action") Integer action,
                                     @RequestParam(value = "reply", required = false) String reply) {
        secondhandService.handleNegotiation(negotiationId, CURRENT_USER_ID, action, reply);
        return "redirect:/secondhand/myNegotiations";
    }

    @GetMapping("/createOrder")
    public String createOrderForm(@RequestParam("itemId") Integer itemId,
                                   @RequestParam(value = "negotiationId", required = false) Integer negotiationId,
                                   Model model) {
        Optional<Item> itemOpt = secondhandService.getItemById(itemId);
        
        if (!itemOpt.isPresent()) {
            return "redirect:/secondhand";
        }
        
        model.addAttribute("item", itemOpt.get());
        model.addAttribute("negotiationId", negotiationId);
        model.addAttribute("finalPrice", itemOpt.get().getCurrentPrice());
        
        return "secondhand/create_order";
    }

    @PostMapping("/doCreateOrder")
    public String doCreateOrder(@RequestParam("itemId") Integer itemId,
                                @RequestParam(value = "negotiationId", required = false) Integer negotiationId,
                                @RequestParam("price") BigDecimal price,
                                @RequestParam("contactWay") String contactWay,
                                @RequestParam(value = "meetingPlace", required = false) String meetingPlace,
                                @RequestParam(value = "buyerMessage", required = false) String buyerMessage) {
        Order order = secondhandService.createOrder(itemId, CURRENT_USER_ID, negotiationId, contactWay, meetingPlace, buyerMessage);
        
        if (order == null) {
            return "redirect:/secondhand";
        }
        
        return "redirect:/secondhand/order?id=" + order.getOid();
    }

    @GetMapping("/myOrders")
    public String myOrders(@RequestParam(value = "status", required = false) Integer status, Model model) {
        List<Order> asBuyer = secondhandService.getMyOrdersAsBuyer(CURRENT_USER_ID, status);
        List<Order> asSeller = secondhandService.getMyOrdersAsSeller(CURRENT_USER_ID, status);
        
        model.addAttribute("asBuyer", asBuyer);
        model.addAttribute("asSeller", asSeller);
        model.addAttribute("currentStatus", status != null ? status : -1);
        
        return "secondhand/my_orders";
    }

    @GetMapping("/order")
    public String orderDetail(@RequestParam("id") Integer orderId, Model model) {
        Optional<Order> orderOpt = secondhandService.getOrderById(orderId);
        
        if (!orderOpt.isPresent()) {
            return "redirect:/secondhand/myOrders";
        }
        
        Order order = orderOpt.get();
        Optional<Item> itemOpt = secondhandService.getItemById(order.getItemId());
        List<Message> messages = secondhandService.getMessagesForOrder(orderId);
        
        model.addAttribute("order", order);
        model.addAttribute("item", itemOpt.orElse(null));
        model.addAttribute("messages", messages);
        model.addAttribute("isBuyer", order.getBuyerId().equals(CURRENT_USER_ID));
        
        return "secondhand/order_detail";
    }

    @PostMapping("/sendMessage")
    @ResponseBody
    public String sendMessage(@RequestParam("orderId") Integer orderId,
                              @RequestParam("content") String content) {
        secondhandService.sendMessage(orderId, CURRENT_USER_ID, content);
        return "success";
    }

    @GetMapping("/updateOrderStatus")
    public String updateOrderStatus(@RequestParam("orderId") Integer orderId,
                                     @RequestParam("status") Integer newStatus,
                                     @RequestParam(value = "reason", required = false) String reason) {
        secondhandService.updateOrderStatus(orderId, CURRENT_USER_ID, newStatus, reason);
        return "redirect:/secondhand/order?id=" + orderId;
    }
}
