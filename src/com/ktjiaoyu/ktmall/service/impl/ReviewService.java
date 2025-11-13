package com.ktjiaoyu.ktmall.service.impl;

import com.ktjiaoyu.ktmall.entity.enums.Review;

import java.util.List;

public interface ReviewService {
    //根据商品ID分页查询
    List<Review> getByProductId(String productId, int page, int pageSize, Integer rating);
    //根据商品ID查询总记录数
    int getCountByProductId(String productId);
}
