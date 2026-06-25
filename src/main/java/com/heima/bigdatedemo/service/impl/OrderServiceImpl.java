package com.heima.bigdatedemo.service.impl;

import com.heima.bigdatedemo.entity.OrderData;
import com.heima.bigdatedemo.entity.PageResult;
import com.heima.bigdatedemo.entity.StatItem;
import com.heima.bigdatedemo.mapper.OrderMapper;
import com.heima.bigdatedemo.service.OrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@Service
public class OrderServiceImpl implements OrderService {

    private static final String CATEGORY_AMOUNT = "category_amount";
    private static final String PROVINCE_AMOUNT = "province_amount";
    private static final String DAILY_AMOUNT = "daily_amount";

    private static final Set<String> VALID_CATEGORIES = Set.of(
            "数码", "家电", "食品", "服饰", "美妆", "母婴", "运动", "图书"
    );
    private static final Set<String> VALID_PROVINCES = Set.of(
            "福建", "广东", "河南", "湖北", "江苏", "山东", "四川", "浙江"
    );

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
    @Transactional
    public OrderData addOrder(OrderData orderData) {
        normalizeAndValidateOrder(orderData);
        orderMapper.insertOrder(orderData);
        applyOrderStats(null, orderData);
        return orderData;
    }

    @Override
    @Transactional
    public void updateOrder(Long id, OrderData orderData) {
        if (id == null) {
            throw new IllegalArgumentException("订单ID不能为空");
        }
        OrderData oldOrder = orderMapper.selectOrderById(id);
        if (oldOrder == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        normalizeAndValidateOrder(orderData);
        orderData.setId(id);
        orderMapper.updateOrder(orderData);
        applyOrderStats(oldOrder, orderData);
    }

    @Override
    @Transactional
    public void deleteOrder(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("订单ID不能为空");
        }
        OrderData oldOrder = orderMapper.selectOrderById(id);
        if (oldOrder == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        orderMapper.deleteOrder(id);
        applyOrderStats(oldOrder, null);
    }

    @Override
    public List<StatItem> listStats(String statType) {
        return orderMapper.selectStatsByType(statType);
    }

    private void normalizeAndValidateOrder(OrderData orderData) {
        if (orderData == null) {
            throw new IllegalArgumentException("订单信息不能为空");
        }
        orderData.setOrderNo(trim(orderData.getOrderNo()));
        orderData.setCustomerName(trim(orderData.getCustomerName()));
        orderData.setProductCategory(trim(orderData.getProductCategory()));
        orderData.setProductName(trim(orderData.getProductName()));
        orderData.setProvince(trim(orderData.getProvince()));

        if (!StringUtils.hasText(orderData.getOrderNo())) {
            throw new IllegalArgumentException("订单号不能为空");
        }
        if (!StringUtils.hasText(orderData.getCustomerName())) {
            throw new IllegalArgumentException("客户不能为空");
        }
        if (!StringUtils.hasText(orderData.getProductCategory())) {
            throw new IllegalArgumentException("分类不能为空");
        }
        if (!VALID_CATEGORIES.contains(orderData.getProductCategory())) {
            throw new IllegalArgumentException("分类不合法");
        }
        if (!StringUtils.hasText(orderData.getProductName())) {
            throw new IllegalArgumentException("商品不能为空");
        }
        if (orderData.getOrderAmount() == null || orderData.getOrderAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("金额必须大于0");
        }
        if (orderData.getOrderDate() == null) {
            throw new IllegalArgumentException("日期不能为空");
        }
        if (!StringUtils.hasText(orderData.getProvince())) {
            throw new IllegalArgumentException("省份不能为空");
        }
        if (!VALID_PROVINCES.contains(orderData.getProvince())) {
            throw new IllegalArgumentException("省份不合法");
        }
    }

    private void applyOrderStats(OrderData oldOrder, OrderData newOrder) {
        Map<StatKey, BigDecimal> deltas = new LinkedHashMap<>();
        addOrderDelta(deltas, oldOrder, BigDecimal.valueOf(-1));
        addOrderDelta(deltas, newOrder, BigDecimal.ONE);
        deltas.forEach(this::applyStatDelta);
    }

    private void addOrderDelta(Map<StatKey, BigDecimal> deltas, OrderData order, BigDecimal sign) {
        if (order == null) {
            return;
        }
        BigDecimal amount = order.getOrderAmount().multiply(sign);
        mergeDelta(deltas, new StatKey(CATEGORY_AMOUNT, order.getProductCategory(), null), amount);
        mergeDelta(deltas, new StatKey(PROVINCE_AMOUNT, order.getProvince(), null), amount);
        mergeDelta(deltas, new StatKey(DAILY_AMOUNT, order.getOrderDate().toString(), order.getOrderDate()), amount);
    }

    private void mergeDelta(Map<StatKey, BigDecimal> deltas, StatKey key, BigDecimal amount) {
        deltas.merge(key, amount, BigDecimal::add);
    }

    private void applyStatDelta(StatKey key, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) == 0) {
            return;
        }
        int updated = orderMapper.increaseStat(key.statType, key.statName, amount);
        if (updated == 0 && amount.compareTo(BigDecimal.ZERO) > 0) {
            orderMapper.insertStat(key.statType, key.statName, amount, key.statDate);
        }
        orderMapper.deleteEmptyStat(key.statType, key.statName);
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    private static class StatKey {
        private final String statType;
        private final String statName;
        private final LocalDate statDate;

        private StatKey(String statType, String statName, LocalDate statDate) {
            this.statType = statType;
            this.statName = statName;
            this.statDate = statDate;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof StatKey statKey)) {
                return false;
            }
            return Objects.equals(statType, statKey.statType)
                    && Objects.equals(statName, statKey.statName);
        }

        @Override
        public int hashCode() {
            return Objects.hash(statType, statName);
        }
    }
}
