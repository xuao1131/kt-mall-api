package com.ktjiaoyu.ktmall.dao.impl;

import com.ktjiaoyu.ktmall.dao.BaseDao;
import com.ktjiaoyu.ktmall.dao.ReviewDao;
import com.ktjiaoyu.ktmall.entity.enums.Review;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReviewDaoImpl extends BaseDao implements ReviewDao {
    @Override
    public List<Review> getByProductId(String productId, int page, int pageSize, Integer rating) {
        String sql="SELECT * FROM kt_review WHERE product_id=? ORDER BY rating DESC LIMIT ?,?";
        try {
            return executeQuery(sql,rs->{
                List<Review> list=new ArrayList<>();
                try {
                    while (rs.next()){
                        list.add(readReview(rs));
                    }
                }catch (SQLException e){
                    e.printStackTrace();
                }
                return list;
            },productId,(page-1)*pageSize,pageSize);
        }catch (SQLException e){
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    @Override
    public int getCountByProductId(String productId) {
        String sql="SELECT count(*) FROM kt_review WHERE product_id=?";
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
            },productId);
        }catch (SQLException e){
            throw new RuntimeException();
        }
    }
    private Review readReview(ResultSet rs) throws SQLException {
        Review review =new Review();
        review.setId(rs.getString("id"));
        review.setOrderId(rs.getString("order_id"));
        review.setProductId(rs.getString("product_id"));
        review.setUserId(rs.getString("user_id"));
        review.setContent(rs.getString("content"));
        review.setRating(rs.getInt("rating"));
        review.setImages(rs.getString("images"));
        review.setCreateTime(rs.getTimestamp("create_time"));
        review.setIsDeleted(rs.getInt("is_deleted"));
        return review;
    }
}
