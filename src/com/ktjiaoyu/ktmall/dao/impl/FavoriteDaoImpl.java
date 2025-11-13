package com.ktjiaoyu.ktmall.dao.impl;

import com.ktjiaoyu.ktmall.dao.BaseDao;
import com.ktjiaoyu.ktmall.dao.FavoriteDao;
import com.ktjiaoyu.ktmall.entity.enums.Favorite;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FavoriteDaoImpl extends BaseDao implements FavoriteDao {
    @Override
    public List<Favorite> getByUserId(String userId, int page, int pageSize, String sortType, String sortOrder) {
        sortType = "time".equals(sortType)?"ktf.create_time":"price";
        String sql="SELECT *,ktf.id AS fid FROM kt_favorite ktf\n" +
                "INNER JOIN kt_product ktp ON ktp.id=ktf.product_id\n" +
                "WHERE ktf.user_id=? ORDER BY "+sortType+" "+sortOrder+" LIMIT ?,?";
        try {
            return executeQuery(sql,rs->{
                List<Favorite> list=new ArrayList<>();
                try {
                    while (rs.next()){
                        list.add(readFavorite(rs));
                    }
                }catch (SQLException e){
                    e.printStackTrace();
                }
                return list;
            },userId,(page-1)*pageSize,pageSize);
        }catch (SQLException e){
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    private Favorite readFavorite(ResultSet rs) {
        Favorite favorite = new Favorite();
        try{
            favorite.setId(rs.getString("fid"));
            favorite.setUserId(rs.getString("user_id"));
            favorite.setProductId(rs.getString("product_id"));
            favorite.setCreateTime(rs.getDate("create_time"));
            favorite.setProductImage(rs.getString("main_image"));
            favorite.setProductPrice(rs.getDouble("price"));
            favorite.setProductTitle(rs.getString("title"));
        }catch (Exception e) {
            throw new RuntimeException(e);
        }
        return favorite;
    }
    private Favorite readFavorites(ResultSet rs) {
        Favorite favorite = new Favorite();
        try{
            favorite.setId(rs.getString("id"));
            favorite.setUserId(rs.getString("user_id"));
            favorite.setProductId(rs.getString("product_id"));
            favorite.setCreateTime(rs.getDate("create_time"));
        }catch (Exception e) {
            throw new RuntimeException(e);
        }
        return favorite;
    }
    @Override
    public Favorite getFavoriteById(String userId, String productId) {
        String sql = "SELECT * FROM kt_favorite WHERE user_id =? AND product_id =?";
        try{
            return executeQuery(sql, rs -> {
                Favorite favorite = null;
                try{
                    if (rs.next()) {
                        favorite = readFavorites(rs);
                    }
                }catch(Exception e){
                    throw new RuntimeException(e);
                }
                return favorite;
            }, userId,productId);
        }catch(Exception e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public int addFavorite(Favorite favorite) {
        String sql = "INSERT INTO kt_favorite(user_id,product_id,create_time) VALUES(?,?,now())";
        try {
            return executeUpdate(sql, favorite.getUserId(), favorite.getProductId());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public int deleteFavoriteById(String userId, String productId) {
        String sql = "DELETE FROM kt_favorite WHERE user_id =? AND product_id =?";
        try {
            return executeUpdate(sql, userId, productId);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public int batchDeleteFavorite(List<String> productIds, String userId) {
        if (productIds == null || productIds.isEmpty()) {
            return 0;
        }
        String placeholders = String.join(",", Collections.nCopies(productIds.size(), "?"));
        String sql = "DELETE FROM kt_favorite WHERE user_id =? AND product_id IN (" + placeholders + ")";
        try {
            return executeUpdate(sql, userId, productIds);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public int getCountByUserId(String userId) {
        String sql="SELECT COUNT(*) FROM kt_favorite WHERE user_id =?";
        try {
            return executeQuery(sql,rs->{
                int row=0;
                try {
                    while (rs.next()){
                        row=rs.getInt(1);
                    }
                }catch (SQLException e){
                    e.printStackTrace();
                }
                return row;
            },userId);
        }catch (SQLException e){
            throw new RuntimeException();
        }
    }
}
