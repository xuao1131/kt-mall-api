package com.ktjiaoyu.ktmall.dao;

import com.ktjiaoyu.ktmall.entity.enums.OrderItem;

import java.util.List;

public interface OrderItemDao {
    //根据订单Id查询订单商品列表
    List<OrderItem> findByOrderId(String orderId);
    //插入当个订单项
    int insert(OrderItem item);
    //批量插入
    int batchInsert(List<OrderItem> items);
}
