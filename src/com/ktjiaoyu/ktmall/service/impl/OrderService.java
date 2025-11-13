package com.ktjiaoyu.ktmall.service.impl;

import com.ktjiaoyu.ktmall.entity.enums.Order;
import com.ktjiaoyu.ktmall.entity.enums.OrderItem;
import com.ktjiaoyu.ktmall.ex.OrderCreateException;

import java.util.List;
import java.util.Map;

public interface OrderService {
    //根据订单编号获取订单信息
    Order getOrderDetail(String orderNumber);
    //创建订单
    void createOrder(Order order, List<OrderItem> items, String remark)throws OrderCreateException;
    //获取订单列表（新增分页和筛选参数）
    List<Order> findOrdersByUserId(String userId, String status, String keyword, String timeRange, int page, int pageSize);
    //获取订单总数（用于分页）
    int getOrderCountByUserId(String userId, String status, String keyword, String timeRange);
    //获取订单统计信息
    Map<String, Integer> getOrderStats(String userId);
    //取消订单
    void cancelOrder(String orderNumber, String userId);
    //确认收货
    void confirmReceiveOrder(String orderNumber, String userId);
    //删除订单
    void deleteOrder(String orderNumber);
    //更新订单
    boolean updateOrder(Order order);
}
