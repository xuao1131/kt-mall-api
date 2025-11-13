package com.ktjiaoyu.ktmall.dao;

import com.ktjiaoyu.ktmall.entity.enums.Cart;
import com.ktjiaoyu.ktmall.vo.CartVO;

import java.util.List;

public interface CartDao {
    //根据用户Id查询购物车列表
    List<CartVO> selectByUserId(String userId);
    //根据Id列表查询购物车项
    List<CartVO> selectByIds(List<String> cartIds);
    //根据用户Id和商品id查询购物车项
    Cart selectByUserAndProduct(String userId,String productId);
    //插入购物车项
    int insert(Cart cart);
    //更新购物车项\
    int update(Cart cart);
    //获取购物车商品数量
    int countByUserId(String userId);
    //删除
    int deleteById(String cartId);
    //批量删除
    int deleteByIds(List<String> cartIds, String userId);
    //新增更新选中状态方法
    int updateSelectedStatus(String cartId, String userId, Integer selected);
    //新增批量更新选中状态方法
    int batchUpdateSelectedStatus(List<String> cartIds, String userId, Integer selected);
}
