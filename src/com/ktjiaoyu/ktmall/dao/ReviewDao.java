package com.ktjiaoyu.ktmall.dao;

import com.ktjiaoyu.ktmall.entity.enums.Review;

import java.util.List;

public interface ReviewDao {
    //根据商品ID分页查询
    List<Review> getByProductId(String productId,int page,int pageSize,Integer rating);
    //根据商品ID查询总记录数
    int getCountByProductId(String productId);
}
