package com.ktjiaoyu.ktmall.dao.impl;

import com.ktjiaoyu.ktmall.dao.BaseDao;
import com.ktjiaoyu.ktmall.dao.OrderDao;
import com.ktjiaoyu.ktmall.dao.ProductDao;
import com.ktjiaoyu.ktmall.entity.enums.Address;
import com.ktjiaoyu.ktmall.entity.enums.Order;
import com.ktjiaoyu.ktmall.entity.enums.OrderItem;
import com.ktjiaoyu.ktmall.entity.enums.enums.OrderStatus;
import com.ktjiaoyu.ktmall.utils.DatabaseUtil;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrderDaoImpl extends BaseDao implements OrderDao {
    public OrderDaoImpl() {
    }
    public OrderDaoImpl(Connection connection) {
        super(connection);
    }

    @Override
    public int insert(Order order) {
        String sql = "INSERT INTO kt_order" +
                "(order_number, user_id, address_id, total_amount, actual_amount," +
                " shipping_fee, payment_method, status, remark, create_time, is_deleted)" +
                " VALUES (?,?,?,?,?,?,?,?,?,now(), 0)";
        try{
            return executeUpdate(sql,
                    order.getOrderNumber(), order.getUserId(), order.getAddressId(),
                    order.getTotalAmount(), order.getActualAmount(), order.getShippingFee(),
                    order.getPaymentMethod(), order.getStatus().name(), order.getRemark());
        }catch (SQLException e){
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public Order findByOrderNumber(String orderNumber) {
        String sql = "SELECT o.*,oi.id as item_id,oi.product_id, \n" +
                "                oi.title as item_title,oi.price,oi.quantity,oi.image, \n" +
                "                a.name as address_name,a.phone as address_phone, \n" +
                "                a.province as address_province,a.city as address_city, \n" +
                "                a.district as address_district,a.detail as address_detail  \n" +
                "                FROM kt_order o \n" +
                "                LEFT JOIN kt_order_item oi ON o.id = oi.order_id \n" +
                "                LEFT JOIN kt_user_address a ON o.address_id = a.id  \n" +
                "                WHERE o.order_number =? and o.is_deleted = 0";
        try {
            return executeQuery(sql, rs -> {
                Order order = null;
                try {
                    while (rs.next()) {
                        if (order == null) {
                            order = readOrder(rs);
                            order.setItems(new ArrayList<>());
                            order.setAddress(readAddress(rs));
                        }
                        OrderItem item = readOrderItem(rs);
                        if (item != null) {
                            order.getItems().add(item);
                        }
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                }
                return order;
            }, orderNumber);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Order> findByUserId(String userId, String status, String keyword, String timeRange, int page, int pageSize) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT * FROM (\n")
                .append("    SELECT \n")
                .append("        o.*,\n")
                .append("        oi.id as item_id, oi.product_id, oi.title as item_title, oi.price, oi.quantity, oi.image, \n")
                .append("        a.name as address_name, a.phone as address_phone, \n")
                .append("        a.province as address_province, a.city as address_city, \n")
                .append("        a.district as address_district, a.detail as address_detail,\n")
                .append("        ROW_NUMBER() OVER (PARTITION BY o.id ORDER BY oi.id) as rn\n")  // 为每个订单的第一条记录标记
                .append("    FROM kt_order o \n")
                .append("    LEFT JOIN kt_order_item oi ON o.id = oi.order_id \n")
                .append("    LEFT JOIN kt_user_address a ON o.address_id = a.id  \n")
                .append("    WHERE o.user_id = ? AND o.is_deleted = 0 \n");

        List<Object> params = new ArrayList<>();
        params.add(userId);

        // 状态筛选
        if (status != null && !status.isEmpty() && !"all".equals(status)) {
            sql.append("    AND o.status = ? \n");
            params.add(status);
        }

        // 关键词搜索（订单号或商品名称）
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("    AND (o.order_number LIKE ? OR oi.title LIKE ?) \n");
            String likeKeyword = "%" + keyword + "%";
            params.add(likeKeyword);
            params.add(likeKeyword);
        }

        // 时间范围筛选
        if (timeRange != null && !timeRange.isEmpty() && !"all".equals(timeRange)) {
            sql.append("    AND o.create_time >= DATE_SUB(NOW(), INTERVAL ? MONTH) \n");
            params.add(Integer.parseInt(timeRange));
        }

        sql.append(") AS ranked_orders \n")
//                .append("WHERE rn = 1 \n")   只取每个订单的第一条记录
                .append("ORDER BY create_time DESC \n");

        // 分页
        if (page > 0 && pageSize > 0) {
            int offset = (page - 1) * pageSize;
            sql.append("LIMIT ? OFFSET ?");
            params.add(pageSize);
            params.add(offset);
        }

        try {
            return executeQuery(sql.toString(), rs -> {
                List<Order> orders = new ArrayList<>();
                try {
                    while (rs.next()) {
                        Order order = readOrder(rs);
                        order.setAddress(readAddress(rs));

                        // 读取订单项信息
                        OrderItem item = readOrderItem(rs);
                        if (item != null) {
                            order.setItems(new ArrayList<>());
                            order.getItems().add(item);
                        }
                        orders.add(order);
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                }
                return orders;
            }, params.toArray());
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }
    @Override
    public int countByUserId(String userId, String status, String keyword, String timeRange) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT COUNT(DISTINCT o.id) FROM kt_order o \n")
                .append("LEFT JOIN kt_order_item oi ON o.id = oi.order_id \n")
                .append("WHERE o.user_id = ? AND o.is_deleted = 0 \n");

        List<Object> params = new ArrayList<>();
        params.add(userId);

        if (status != null && !status.isEmpty() && !"all".equals(status)) {
            sql.append("AND o.status = ? \n");
            params.add(status);
        }

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (o.order_number LIKE ? OR oi.title LIKE ?) \n");
            String likeKeyword = "%" + keyword + "%";
            params.add(likeKeyword);
            params.add(likeKeyword);
        }

        if (timeRange != null && !timeRange.isEmpty() && !"all".equals(timeRange)) {
            sql.append("AND o.create_time >= DATE_SUB(NOW(), INTERVAL ? MONTH) \n");
            params.add(Integer.parseInt(timeRange));
        }

        try {
            return executeQuery(sql.toString(), rs -> {
                try {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
                return 0;
            }, params.toArray());
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int countByUserIdAndStatus(String userId, String status) {
        String sql = "SELECT COUNT(*) FROM kt_order WHERE user_id = ? AND status = ? AND is_deleted = 0";
        try {
            return executeQuery(sql, rs -> {
                try {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
                return 0;
            }, userId, status);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int cancelByOrderNumber(String orderNumber, String userId) {
        Connection conn = null;
        boolean isExternalConnection = (this.connection != null);

        try {
            conn = getConnection();
            if (!isExternalConnection) {
                conn.setAutoCommit(false);
            }

            // 1. 检查订单状态是否为待支付，并且属于该用户
            String checkSql = "SELECT id, status FROM kt_order WHERE order_number = ? AND user_id = ? AND is_deleted = 0";
            Order order = executeQuery(checkSql, rs -> {
                try {
                    if (rs.next()) {
                        Order o = new Order();
                        o.setId(rs.getString("id"));
                        o.setStatus(OrderStatus.fromValue(rs.getString("status")));
                        return o;
                    }
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
                return null;
            }, orderNumber, userId);

            if (order == null) {
                throw new SQLException("订单不存在或无权操作");
            }

            if (order.getStatus() != OrderStatus.WAIT_PAY) {
                throw new SQLException("只有待支付状态的订单才能取消");
            }

            // 2. 获取订单项信息用于恢复库存
            String itemsSql = "SELECT product_id, quantity FROM kt_order_item WHERE order_id = ?";
            List<Map<String, Object>> orderItems = executeQuery(itemsSql, rs -> {
                List<Map<String, Object>> items = new ArrayList<>();
                while (true) {
                    try {
                        if (!rs.next()) break;
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                    Map<String, Object> item = new HashMap<>();
                    try {
                        item.put("productId", rs.getString("product_id"));
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                    try {
                        item.put("quantity", rs.getInt("quantity"));
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                    items.add(item);
                }
                return items;
            }, order.getId());

            // 3. 恢复商品库存和销量
            ProductDao productDao = new ProductDaoImpl(conn);
            for (Map<String, Object> item : orderItems) {
                String productId = (String) item.get("productId");
                int quantity = (Integer) item.get("quantity");
                if (productDao.updateStockAndSales(productId, quantity, -quantity) <= 0) {
                    throw new SQLException("恢复商品库存失败，商品ID: " + productId);
                }
            }

            // 4. 更新订单状态为已取消
            String updateSql = "UPDATE kt_order SET status = ?, cancel_time = NOW() WHERE order_number = ? AND user_id = ?";
            int result = executeUpdate(updateSql, OrderStatus.CANCELLED.name(), orderNumber, userId);

            if (result > 0) {
                if (!isExternalConnection) {
                    conn.commit();
                }
                return result;
            } else {
                if (!isExternalConnection) {
                    conn.rollback();
                }
                return 0;
            }

        } catch (SQLException e) {
            try {
                if (!isExternalConnection && conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            throw new RuntimeException("取消订单失败: " + e.getMessage());
        } finally {
            if (!isExternalConnection) {
                DatabaseUtil.closeAll(conn, null, null);
            }
        }
    }


    @Override
    public int confirmReceiveByOrderNumber(String orderNumber,String userId) {
        Connection conn = null;
        boolean isExternalConnection = (this.connection != null);

        try {
            conn = getConnection();
            if (!isExternalConnection) {
                conn.setAutoCommit(false);
            }

            // 1. 检查订单状态是否为待收货，并且属于该用户
            String checkSql = "SELECT id, status FROM kt_order WHERE order_number = ? AND user_id = ? AND is_deleted = 0";
            Order order = executeQuery(checkSql, rs -> {
                try {
                    if (rs.next()) {
                        Order o = new Order();
                        o.setId(rs.getString("id"));
                        o.setStatus(OrderStatus.fromValue(rs.getString("status")));
                        return o;
                    }
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
                return null;
            }, orderNumber, userId);

            if (order == null) {
                throw new SQLException("订单不存在或无权操作");
            }

            if (order.getStatus() != OrderStatus.WAIT_RECEIVE) {
                throw new SQLException("只有待收货状态的订单才能确认收货");
            }

            // 2. 更新订单状态为已完成
            String updateSql = "UPDATE kt_order SET status = ?, complete_time = NOW() WHERE order_number = ? AND user_id = ?";
            int result = executeUpdate(updateSql, OrderStatus.COMPLETED.name(), orderNumber, userId);

            if (result > 0) {
                if (!isExternalConnection) {
                    conn.commit();
                }
                return result;
            } else {
                if (!isExternalConnection) {
                    conn.rollback();
                }
                return 0;
            }

        } catch (SQLException e) {
            try {
                if (!isExternalConnection && conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            throw new RuntimeException("确认收货失败: " + e.getMessage());
        } finally {
            if (!isExternalConnection) {
                DatabaseUtil.closeAll(conn, null, null);
            }
        }
    }

    @Override
    public void confirmReceiveByOrderNumberAndStatus(String orderNumber) {
        String sql = "DELETE FROM kt_order WHERE order_number = ?";
        try {
            executeUpdate(sql, orderNumber);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public int updateOrder(Order order) {
        String sql = "UPDATE kt_order SET status = ?,payment_method = ?,trade_no=?,pay_time=? WHERE id = ? and is_deleted = 0";
        try{
            return executeUpdate(sql,
                    order.getStatus().name(),
                    order.getPaymentMethod(),
                    order.getTradeNo(),
                    order.getPayTime(),
                    order.getId()
            );
        }catch (SQLException e){
            e.printStackTrace();
        }
        return 0;
    }

    private Order readOrder(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setId(rs.getString("id"));
        order.setOrderNumber(rs.getString("order_number"));
        order.setUserId(rs.getString("user_id"));
        order.setAddressId(rs.getString("address_id"));
        order.setTotalAmount(rs.getBigDecimal("total_amount"));
        order.setActualAmount(rs.getBigDecimal("actual_amount"));
        order.setShippingFee(rs.getBigDecimal("shipping_fee"));
        order.setPaymentMethod(rs.getString("payment_method"));
        order.setStatus(OrderStatus.fromValue(rs.getString("status")));
        order.setRemark(rs.getString("remark"));
        order.setCancelTime(rs.getTimestamp("cancel_time"));
        order.setPayTime(rs.getTimestamp("pay_time"));
        order.setDeliveryTime(rs.getTimestamp("delivery_time"));
        order.setCompleteTime(rs.getTimestamp("complete_time"));
        order.setCreateTime(rs.getTimestamp("create_time"));
        order.setIsDeleted(rs.getInt("is_deleted"));
        return order;
    }

    private OrderItem readOrderItem(ResultSet rs) throws SQLException {
        String itemId = rs.getString("item_id");
        if (itemId == null) {
            return null;
        }
        OrderItem item = new OrderItem();
        item.setId(itemId);
        item.setProductId(rs.getString("product_id"));
        item.setTitle(rs.getString("item_title"));
        item.setPrice(rs.getBigDecimal("price"));
        item.setQuantity(rs.getInt("quantity"));
        item.setImage(rs.getString("image"));
        return item;
    }

    private Address readAddress(ResultSet rs) throws SQLException {
        String addressName = rs.getString("address_name");
        if (addressName == null) {
            return null;
        }
        Address address = new Address();
        address.setName(addressName);
        address.setPhone(rs.getString("address_phone"));
        address.setProvince(rs.getString("address_province"));
        address.setCity(rs.getString("address_city"));
        address.setDistrict(rs.getString("address_district"));
        address.setDetail(rs.getString("address_detail"));
        return address;
    }
    @FunctionalInterface
    interface ResultSetHandler<T> {
        T handle(ResultSet rs) throws SQLException;
    }
}
