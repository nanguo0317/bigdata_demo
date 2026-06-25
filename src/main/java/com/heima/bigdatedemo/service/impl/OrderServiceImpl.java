package com.heima.bigdatedemo.service.impl;

import com.heima.bigdatedemo.entity.OrderData;
import com.heima.bigdatedemo.entity.PageResult;
import com.heima.bigdatedemo.entity.StatItem;
import com.heima.bigdatedemo.mapper.OrderMapper;
import com.heima.bigdatedemo.service.OrderService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;

    public OrderServiceImpl(OrderMapper orderMapper) {
        this.orderMapper = orderMapper;
    }

    @Override
    public PageResult<OrderData> listOrders(int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 10), 100);
        int offset = (safePage - 1) * safeSize;
        long total = orderMapper.countOrders();
        List<OrderData> records = orderMapper.selectOrdersPage(offset, safeSize);
        return new PageResult<>(records, total, safePage, safeSize);
    }

    @Override
    public List<StatItem> listStats(String statType) {
        return orderMapper.selectStatsByType(statType);
    }
}
