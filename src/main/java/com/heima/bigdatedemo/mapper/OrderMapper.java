package com.heima.bigdatedemo.mapper;

import com.heima.bigdatedemo.entity.OrderData;
import com.heima.bigdatedemo.entity.StatItem;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface OrderMapper {

    List<OrderData> selectOrdersPage(@Param("offset") int offset, @Param("size") int size);

    long countOrders();

    List<StatItem> selectStatsByType(@Param("statType") String statType);
}
