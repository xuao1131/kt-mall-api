package com.ktjiaoyu.ktmall.service.impl.impl;

import com.ktjiaoyu.ktmall.dao.ReviewDao;
import com.ktjiaoyu.ktmall.dao.impl.ReviewDaoImpl;
import com.ktjiaoyu.ktmall.entity.enums.Review;
import com.ktjiaoyu.ktmall.service.impl.ReviewService;

import java.util.List;

public class ReviewServiceImpl implements ReviewService {
    private ReviewDao reviewDao=new ReviewDaoImpl();
    @Override
    public List<Review> getByProductId(String productId, int page, int pageSize, Integer rating) {
        return reviewDao.getByProductId(productId, page, pageSize, rating);
    }

    @Override
    public int getCountByProductId(String productId) {
        return reviewDao.getCountByProductId(productId);
    }
}
