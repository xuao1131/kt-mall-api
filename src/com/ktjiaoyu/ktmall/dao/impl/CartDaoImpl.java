package com.ktjiaoyu.ktmall.dao.impl;

import com.ktjiaoyu.ktmall.dao.BaseDao;
import com.ktjiaoyu.ktmall.dao.CartDao;
import com.ktjiaoyu.ktmall.entity.enums.Cart;
import com.ktjiaoyu.ktmall.utils.DatabaseUtil;
import com.ktjiaoyu.ktmall.vo.CartVO;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CartDaoImpl extends BaseDao implements CartDao {
    public CartDaoImpl(){

    }

    public CartDaoImpl(Connection connection) {
        super(connection);
    }

    @Override
    public List<CartVO> selectByUserId(String userId) {
        String sql="SELECT c.*,p.title,p.main_image AS mainImage,p.price " +
                "FROM kt_cart c " +
                "LEFT JOIN kt_product p ON c.product_id = p.id " +
                "WHERE c.user_id = ? ";
        try{
            return executeQuery(sql,rs->{
                List<CartVO> list = new ArrayList<>();
                try{
                    while (rs.next()){
                        list.add(readCartVo(rs));
                    }
                }catch (SQLException e){
                    e.printStackTrace();
                }
                return list;
            },userId);
        }catch (SQLException e){
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    @Override
    public List<CartVO> selectByIds(List<String> cartIds) {
        if (cartIds==null||cartIds.isEmpty()){
            return new ArrayList<>();
        }
        String placeholders=String.join(",", Collections.nCopies(cartIds.size(),"?"));
        String sql="SELECT c.*,p.title,p.main_image AS mainImage,p.price " +
                "FROM kt_cart c " +
                "LEFT JOIN kt_product p ON c.product_id = p.id " +
                "WHERE c.id IN ("+placeholders+")";
        try{
            return executeQuery(sql,rs->{
                List<CartVO> list = new ArrayList<>();
                try{
                    while (rs.next()){
                        list.add(readCartVo(rs));
                    }
                }catch (SQLException e){
                    e.printStackTrace();
                }
                return list;
            },cartIds.toArray());
        }catch (SQLException e){
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    @Override
    public Cart selectByUserAndProduct(String userId, String productId) {
        String sql="SELECT * FROM kt_cart WHERE user_id =? AND product_id = ?";
        try{
            return executeQuery(sql,rs->{
                try{
                    if (rs.next()){
                        return readCart(rs);
                    }
                }catch (SQLException e){
                    e.printStackTrace();
                }
                return null;
            },userId,productId);
        }catch (SQLException e){
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public int insert(Cart cart) {
        String sql="INSERT INTO kt_cart(user_id,product_id,quantity,selected) VAlUES (?,?,?,?)";
        Connection conn=null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try{
            conn=getConnection();
            stmt=conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1,cart.getUserId());
            stmt.setString(2,cart.getProductId());
            stmt.setInt(3,cart.getQuantity());
            stmt.setInt(4,cart.getSelected());
            int rows=stmt.executeUpdate();
            if (rows>0){
                rs=stmt.getGeneratedKeys();
                if (rs.next()){
                cart.setId(String.valueOf(rs.getLong(1)));
                return rows;
                }
            }
            return 0;
        }catch (SQLException e){
            e.printStackTrace();
            return 0;
        }finally {
            DatabaseUtil.closeAll(conn,stmt,rs);
        }
    }

    @Override
    public int update(Cart cart) {
        String sql="UPDATE kt_cart SET quantity = ?," +
                "update_time = now() WHERE id=?";
        try{
            return executeUpdate(sql,cart.getQuantity(),cart.getId());
        }catch (SQLException e){
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int countByUserId(String userId) {
        String sql = "SELECT COUNT(*) FROM kt_cart WHERE user_id = ?";
        try{
            return executeQuery(sql,rs->{
                try{
                    if (rs.next()){
                        return rs.getInt(1);
                    }
                }catch (SQLException e){
                    e.printStackTrace();
                }
                return 0;
            },userId);
        }catch (SQLException e){
            e.printStackTrace();
            return 0;
        }
    }

    @Override
    public int deleteById(String cartId) {
        String sql = "DELETE FROM kt_cart WHERE id = ?";
        try {
            return executeUpdate(sql, cartId);
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

        @Override
        public int deleteByIds(List<String> cartIds, String userId) {
            if (cartIds == null || cartIds.isEmpty()) {
                return 0;
            }

            // 创建占位符
            String placeholders = String.join(",", Collections.nCopies(cartIds.size(), "?"));
            String sql = "DELETE FROM kt_cart WHERE id IN (" + placeholders + ") AND user_id = ?";

            try {
                // 构建参数数组：cartIds + userId
                List<Object> params = new ArrayList<>(cartIds);
                params.add(userId);

                return executeUpdate(sql, params.toArray());
            } catch (SQLException e) {
                e.printStackTrace();
                return 0;
            }
        }

    // 新增更新选中状态方法
    @Override
    public int updateSelectedStatus(String cartId, String userId, Integer selected) {
        String sql = "UPDATE kt_cart SET selected = ?, update_time = now() WHERE id = ? AND user_id = ?";
        try {
            return executeUpdate(sql, selected, cartId, userId);
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    // 新增批量更新选中状态方法
    @Override
    public int batchUpdateSelectedStatus(List<String> cartIds, String userId, Integer selected) {
        if (cartIds == null || cartIds.isEmpty()) {
            return 0;
        }

        // 创建占位符
        String placeholders = String.join(",", Collections.nCopies(cartIds.size(), "?"));
        String sql = "UPDATE kt_cart SET selected = ?, update_time = now() WHERE id IN (" + placeholders + ") AND user_id = ?";

        try {
            // 构建参数数组：selected + cartIds + userId
            List<Object> params = new ArrayList<>();
            params.add(selected);
            params.addAll(cartIds);
            params.add(userId);

            return executeUpdate(sql, params.toArray());
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    private CartVO readCartVo(ResultSet rs) throws SQLException{
        CartVO cartVO = new CartVO();
        cartVO.setId(rs.getString("id"));
        cartVO.setUserId(rs.getString("user_id"));
        cartVO.setProductId(rs.getString("product_id"));
        cartVO.setQuantity(rs.getInt("quantity"));
        cartVO.setSelected(rs.getInt("selected"));
        cartVO.setTitle(rs.getString("title"));
        cartVO.setMainImage(rs.getString("mainImage"));
        cartVO.setPrice(rs.getDouble("price"));
        return cartVO;
    }
    private Cart readCart(ResultSet rs) throws SQLException{
        Cart cart = new Cart();
        cart.setId(rs.getString("id"));
        cart.setUserId(rs.getString("user_id"));
        cart.setProductId(rs.getString("product_id"));
        cart.setQuantity(rs.getInt("quantity"));
        cart.setSelected(rs.getInt("selected"));
        cart.setCreateTime(rs.getTimestamp("create_time"));
        cart.setUpdateTime(rs.getTimestamp("update_time"));
        return cart;
    }
}
