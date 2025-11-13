package com.ktjiaoyu.ktmall.dao;

import com.ktjiaoyu.ktmall.entity.enums.Favorite;

import java.util.List;

public interface FavoriteDao {
    //根据用户id分页查询收藏列表
    List<Favorite> getByUserId(String userId,int page,int pageSize,String sortType,String sortOrder);
    //根据商品id和用户id查询是否收藏
    Favorite getFavoriteById(String userId,String productId);
    //添加收藏
    int addFavorite(Favorite favorite);
    //根据商品id和用户id删除收藏
    int deleteFavoriteById(String userId,String productId);
    //批量添加收藏
    int batchDeleteFavorite(List<String> productIds,String userId);
    int getCountByUserId(String userId);
}
