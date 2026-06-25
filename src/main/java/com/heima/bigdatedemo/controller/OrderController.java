package com.heima.bigdatedemo.controller;

import com.heima.bigdatedemo.entity.OrderData;
import com.heima.bigdatedemo.entity.PageResult;
import com.heima.bigdatedemo.entity.StatItem;
import com.heima.bigdatedemo.service.OrderService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/api/orders")
    public PageResult<OrderData> orders(@RequestParam(defaultValue = "1") int page,
                                        @RequestParam(defaultValue = "20") int size) {
        return orderService.listOrders(page, size);
    }

    @GetMapping("/api/stats/category")
    public List<StatItem> categoryStats() {
        return orderService.listStats("category_amount");
    }

    @GetMapping("/api/stats/province")
    public List<StatItem> provinceStats() {
        return orderService.listStats("province_amount");
    }

    @GetMapping("/api/stats/daily")
    public List<StatItem> dailyStats() {
        return orderService.listStats("daily_amount");
    }
}
