package com.heima.bigdatedemo.mapper;

import com.heima.bigdatedemo.entity.OrderData;
import com.heima.bigdatedemo.entity.StatItem;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface OrderMapper {

    List<OrderData> selectOrdersPage(@Param("offset") int offset, @Param("size") int size);

    OrderData selectOrderById(@Param("id") Long id);

    long countOrders();

    int insertOrder(OrderData orderData);

    int updateOrder(OrderData orderData);

    int deleteOrder(@Param("id") Long id);

    int increaseStat(@Param("statType") String statType,
                     @Param("statName") String statName,
                     @Param("amount") java.math.BigDecimal amount);

    int insertStat(@Param("statType") String statType,
                   @Param("statName") String statName,
                   @Param("amount") java.math.BigDecimal amount,
                   @Param("statDate") java.time.LocalDate statDate);

    int deleteEmptyStat(@Param("statType") String statType, @Param("statName") String statName);

    List<StatItem> selectStatsByType(@Param("statType") String statType);
}
