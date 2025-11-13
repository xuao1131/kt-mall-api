package com.ktjiaoyu.ktmall.service.impl.impl;

import com.ktjiaoyu.ktmall.dao.FavoriteDao;
import com.ktjiaoyu.ktmall.dao.impl.FavoriteDaoImpl;
import com.ktjiaoyu.ktmall.entity.enums.Favorite;
import com.ktjiaoyu.ktmall.service.impl.FavoriteService;

import java.util.List;

public class FavoriteServiceImpl implements FavoriteService {
    private final FavoriteDao favoriteDao = new FavoriteDaoImpl();
    @Override
    public List<Favorite> getByUserId(String userId, int page, int pageSize, String sortType, String sortOrder) {
        return favoriteDao.getByUserId(userId, page, pageSize, sortType, sortOrder);
    }

    @Override
    public Favorite getFavoriteById(String userId, String productId) {
        return favoriteDao.getFavoriteById(userId, productId);
    }

    @Override
    public int addFavorite(Favorite favorite) {
        return favoriteDao.addFavorite(favorite);
    }

    @Override
    public int deleteFavoriteById(String userId, String productId) {
        return favoriteDao.deleteFavoriteById(userId, productId);
    }

    @Override
    public int batchDeleteFavorite(List<String> productIds, String userId) {
        return favoriteDao.batchDeleteFavorite(productIds, userId);
    }

    @Override
    public int getCountByUserId(String userId) {
        return favoriteDao.getCountByUserId(userId);
    }
}
