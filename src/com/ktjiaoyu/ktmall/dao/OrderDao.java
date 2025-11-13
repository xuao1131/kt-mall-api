package com.ktjiaoyu.ktmall.dao;

import com.ktjiaoyu.ktmall.entity.enums.Order;

import java.util.List;

public interface OrderDao {
    //插入订单
    int insert(Order order);
    //根据订单号获取订单信息
    Order findByOrderNumber(String orderNumber);
    //获取订单列表
    List<Order> findByUserId(String userId, String status, String keyword, String timeRange, int page, int pageSize);
    //获取订单总数
    int countByUserId(String userId, String status, String keyword, String timeRange);
    //根据状态获取订单数量
    int countByUserIdAndStatus(String userId, String status);
    //取消订单
    int cancelByOrderNumber(String orderNumber, String userId);
    //确认收货
    int confirmReceiveByOrderNumber(String orderNumber, String userId);
    //删除订单
    void confirmReceiveByOrderNumberAndStatus(String orderNumber);
    //再次购买

    //更新订单
    int updateOrder(Order order);
}
