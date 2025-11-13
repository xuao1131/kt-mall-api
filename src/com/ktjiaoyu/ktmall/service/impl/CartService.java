package com.ktjiaoyu.ktmall.service.impl;

import com.ktjiaoyu.ktmall.entity.enums.Cart;
import com.ktjiaoyu.ktmall.vo.CartVO;

import java.util.List;

public interface CartService {
    List<CartVO> getCartList(String userId);
    List<CartVO> getItemById(List<String> cartIds);
    String addToCart(String userId,String productId,Integer quantity);
    int getCartCount(String userId);
    boolean removeItem(String cartId);
    boolean removeItems(List<String> cartIds, String userId);
    // 新增更新选中状态方法
    boolean updateSelected(String cartId, String userId, Integer selected);
    // 新增批量更新选中状态方法
    boolean batchUpdateSelected(List<String> cartIds, String userId, Integer selected);

    //更新
    int update(Cart cart);
}
