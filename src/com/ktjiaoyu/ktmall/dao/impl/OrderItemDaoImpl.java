package com.ktjiaoyu.ktmall.dao.impl;

import com.ktjiaoyu.ktmall.dao.BaseDao;
import com.ktjiaoyu.ktmall.dao.OrderItemDao;
import com.ktjiaoyu.ktmall.entity.enums.OrderItem;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrderItemDaoImpl extends BaseDao implements OrderItemDao {
    public OrderItemDaoImpl(){

    }
    public OrderItemDaoImpl(Connection connection){
        super(connection);
    }
    @Override
    public List<OrderItem> findByOrderId(String orderId) {
        String sql = "SELECT * FROM kt_order_item WHERE order_id = ?";
        try{
            return executeQuery(sql,rs->{
                List<OrderItem> list = new ArrayList<>();
                try{
                    while (rs.next()){
                        list.add(readOrderItem(rs));
                    }
                }catch (SQLException e){
                    e.printStackTrace();
                }
                return list;
            },orderId);
        }catch (SQLException e){
            e.printStackTrace();
        }
        return new ArrayList<>();
    }
    private OrderItem readOrderItem(ResultSet rs) throws SQLException{
        OrderItem item = new OrderItem();
        item.setId(rs.getString("id"));
        item.setOrderId(rs.getString("order_id"));
        item.setProductId(rs.getString("product_id"));
        item.setTitle(rs.getString("title"));
        item.setPrice(rs.getBigDecimal("price"));
        item.setQuantity(rs.getInt("quantity"));
        item.setImage(rs.getString("image"));
        return item;
    }

    @Override
    public int insert(OrderItem item) {
        String sql ="INSERT INTO kt_order_item " +
                " (order_id,product_id,title,price,quantity,image) " +
                "VALUES(?,?,?,?,?,?)";
        try{
            return executeUpdate(sql,item.getOrderId(),item.getProductId(),
                    item.getTitle(),item.getPrice(),
                    item.getQuantity(),item.getImage());
        }catch (Exception e){
            e.printStackTrace();
            return 0;
        }
    }

    @Override
    public int batchInsert(List<OrderItem> items) {
        int count = 0;
        if (items != null){
            for (OrderItem item:items){
                if (insert(item)>0){
                    count++;
                }
            }
        }
        return count;
    }
}
