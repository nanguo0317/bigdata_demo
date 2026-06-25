package com.heima.bigdatedemo.service;

import com.heima.bigdatedemo.entity.OrderData;
import com.heima.bigdatedemo.entity.PageResult;
import com.heima.bigdatedemo.entity.StatItem;

import java.util.List;

public interface OrderService {

    PageResult<OrderData> listOrders(int page, int size);

    List<StatItem> listStats(String statType);
}
