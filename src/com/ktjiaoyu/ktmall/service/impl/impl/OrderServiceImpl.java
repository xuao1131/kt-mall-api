package com.ktjiaoyu.ktmall.service.impl.impl;

import com.ktjiaoyu.ktmall.dao.*;
import com.ktjiaoyu.ktmall.dao.impl.CartDaoImpl;
import com.ktjiaoyu.ktmall.dao.impl.OrderDaoImpl;
import com.ktjiaoyu.ktmall.dao.impl.OrderItemDaoImpl;
import com.ktjiaoyu.ktmall.dao.impl.ProductDaoImpl;
import com.ktjiaoyu.ktmall.entity.enums.Order;
import com.ktjiaoyu.ktmall.entity.enums.OrderItem;
import com.ktjiaoyu.ktmall.entity.enums.Product;
import com.ktjiaoyu.ktmall.entity.enums.enums.OrderStatus;
import com.ktjiaoyu.ktmall.ex.OrderCreateException;
import com.ktjiaoyu.ktmall.service.impl.OrderService;
import com.ktjiaoyu.ktmall.utils.DatabaseUtil;
import com.ktjiaoyu.ktmall.utils.OrderUtil;
import com.ktjiaoyu.ktmall.vo.CartVO;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.util.*;

public class OrderServiceImpl extends BaseDao implements OrderService {
    private final OrderDao orderDao = new OrderDaoImpl();

    @Override
    public Order getOrderDetail(String orderNumber) {
        return orderDao.findByOrderNumber(orderNumber);
    }

    @Override
    public List<Order> findOrdersByUserId(String userId, String status, String keyword, String timeRange, int page, int pageSize) {
        return orderDao.findByUserId(userId, status, keyword, timeRange, page, pageSize);
    }

    @Override
    public int getOrderCountByUserId(String userId, String status, String keyword, String timeRange) {
        return orderDao.countByUserId(userId, status, keyword, timeRange);
    }

    @Override
    public Map<String, Integer> getOrderStats(String userId) {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("waitPay", orderDao.countByUserIdAndStatus(userId, OrderStatus.WAIT_PAY.name()));
        stats.put("waitShip", orderDao.countByUserIdAndStatus(userId, OrderStatus.WAIT_SHIP.name()));
        stats.put("waitReceive", orderDao.countByUserIdAndStatus(userId, OrderStatus.WAIT_RECEIVE.name()));
        stats.put("completed", orderDao.countByUserIdAndStatus(userId, OrderStatus.COMPLETED.name()));
        stats.put("cancelled", orderDao.countByUserIdAndStatus(userId, OrderStatus.CANCELLED.name()));
        return stats;
    }

    @Override
    public void cancelOrder(String orderNumber, String userId) {
        try {
            int result = orderDao.cancelByOrderNumber(orderNumber, userId);
            if (result <= 0) {
                throw new RuntimeException("取消订单失败");
            }
        } catch (Exception e) {
            throw new RuntimeException("取消订单失败: " + e.getMessage());
        }
    }

    @Override
    public void confirmReceiveOrder(String orderNumber, String userId) {
        try {
            int result = orderDao.confirmReceiveByOrderNumber(orderNumber, userId);
            if (result <= 0) {
                throw new RuntimeException("确认收货失败");
            }
        } catch (Exception e) {
            throw new RuntimeException("确认收货失败: " + e.getMessage());
        }
    }

    @Override
    public void deleteOrder(String orderNumber) {
        orderDao.confirmReceiveByOrderNumberAndStatus(orderNumber);
    }

    @Override
    public boolean updateOrder(Order order) {
        return orderDao.updateOrder(order)>0;
    }


    // 原有的创建订单方法保持不变
    @Override
    public void createOrder(Order order, List<OrderItem> items, String remark) throws OrderCreateException {
        // 原有的创建订单逻辑保持不变
        String commonErrorMsg = "订单创建失败，请稍后重试";
        Connection conn = null;
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<OrderItem>();
        List<String> cartIds = new ArrayList<String>();
        boolean isFromCart = false;
        try {
            conn = DatabaseUtil.getConnection();
            conn.setAutoCommit(false);
            isFromCart = validateOrderFrom(items);
            CartDao cartDao = new CartDaoImpl(conn);
            ProductDao productDao = new ProductDaoImpl(conn);
            if (isFromCart) {
                List<CartVO> cartItems = cartDao.selectByUserId(order.getUserId());
                cartIds = validateCartItems(items, cartItems);
                System.out.println(cartIds);
            }
            for (OrderItem paramItem : items) {
                Product product = productDao.findById(paramItem.getProductId());
                if (product == null || product.getStatus().equals(0)) {
                    System.out.println("商品不存在或已下架 : " + paramItem.getProductId());
                    throw new OrderCreateException("商品不存在或已下架");
                }
                if (product.getStock() < paramItem.getQuantity()) {
                    String error = "商品【" + product.getTitle() + "】库存不足!";
                    throw new OrderCreateException(error);
                }
                if (product.getPrice() == null || product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
                    String error = "商品【" + product.getTitle() + "】价格异常!";
                    throw new OrderCreateException(error);
                }

                //创建订单项
                OrderItem orderItem = new OrderItem();
                orderItem.setProductId(paramItem.getProductId());
                orderItem.setTitle(product.getTitle());
                orderItem.setPrice(product.getPrice());
                orderItem.setQuantity(paramItem.getQuantity());
                orderItem.setImage(product.getMainImage());
                orderItems.add(orderItem);
                BigDecimal itemTotal = orderItem.getPrice().multiply(new BigDecimal(paramItem.getQuantity().toString())).setScale(2, RoundingMode.HALF_UP);
                totalAmount = totalAmount.add(itemTotal);
                if (productDao.updateStockAndSales(paramItem.getProductId(), -orderItem.getQuantity(), orderItem.getQuantity()) <= 0) {
                    System.out.println("更新商品【" + paramItem.getTitle() + "】库存失败!");
                    throw new OrderCreateException(commonErrorMsg);
                }
            }
            order.setOrderNumber(OrderUtil.generate());
            order.setTotalAmount(totalAmount);
            order.setActualAmount(totalAmount);
            order.setShippingFee(BigDecimal.ZERO);
            order.setStatus(order.getStatus() == null ? OrderStatus.WAIT_PAY : order.getStatus());
            order.setIsDeleted(0);
            OrderDao orderDao = new OrderDaoImpl(conn);
            if (orderDao.insert(order) <= 0) {
                System.out.println("新增订单信息失败：OrderNumber=" + order.getOrderNumber());
                throw new OrderCreateException(commonErrorMsg);
            }
            Order savedOrder = orderDao.findByOrderNumber(order.getOrderNumber());
            if (savedOrder == null) {
                System.out.println("根据订单号查询订单信息失败：OrderNumber=" + order.getOrderNumber());
                throw new OrderCreateException(commonErrorMsg);
            }
            String orderId = savedOrder.getId();
            for (OrderItem item : orderItems) {
                item.setOrderId(orderId);
            }
            OrderItemDao orderItemDao = new OrderItemDaoImpl(conn);
            if (orderItemDao.batchInsert(orderItems) != orderItems.size()) {
                System.out.println("保存订单项失败：OrderNumber=" + order.getOrderNumber());
                throw new OrderCreateException(commonErrorMsg);
            }
            if (isFromCart && !cartIds.isEmpty()) {
                if (cartDao.deleteByIds(cartIds,order.getUserId()) != cartIds.size()) {
                    System.out.println("删除购物车数据失败：OrderNumber=" + order.getOrderNumber());
                    throw new OrderCreateException(commonErrorMsg);
                }
            }
            conn.commit();
        } catch (Exception e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            if (e instanceof OrderCreateException) {
                throw (OrderCreateException) e;
            }
        } finally {
            DatabaseUtil.closeAll(conn, null, null);
        }
    }
    // 原有的辅助方法保持不变
    private List<String> validateCartItems(List<OrderItem> items, List<CartVO> cartItems) throws OrderCreateException {
        List<String> cartIds = new ArrayList<>();
        Map<String, CartVO> cartMap = new HashMap<>();
        for (CartVO cart : cartItems) {
            cartMap.put(cart.getId(), cart);
        }

        for (OrderItem item : items) {
            CartVO cart = cartMap.get(item.getCartId());
            if (cart == null
                    || !cart.getProductId().equals(item.getProductId())
                    || !cart.getQuantity().equals(item.getQuantity())
                    || !cart.getSelected().equals(1)) {
                throw new OrderCreateException("订单提交数据异常，请刷新后重试");
            }
            cartIds.add(item.getCartId());
        }
        return cartIds;
    }

    private boolean validateOrderFrom(List<OrderItem> items) throws OrderCreateException{
        String errorMsg = "订单提交数据异常，请刷新后重试";
        boolean isFromCart;
        if(items == null || items.isEmpty()){
            throw new OrderCreateException(errorMsg);
        }
        Set<String> productIds = new HashSet<String>();
        for (OrderItem item : items) {
            if (!productIds.add(item.getProductId())) {
                throw new OrderCreateException(errorMsg);
            }
        }
        isFromCart = items.get(0).getCartId() != null && !items.get(0).getCartId().trim().isEmpty();
        for (int i = 1; i < items.size(); i++) {
            boolean isCart = items.get(i).getCartId() != null && !items.get(i).getCartId().trim().isEmpty();
            if (isCart != isFromCart) {
                throw new OrderCreateException(errorMsg);
            }
        }
        return isFromCart;
    }
}
