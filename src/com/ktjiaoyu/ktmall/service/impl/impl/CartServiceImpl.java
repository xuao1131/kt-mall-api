package com.ktjiaoyu.ktmall.service.impl.impl;

import com.ktjiaoyu.ktmall.dao.CartDao;
import com.ktjiaoyu.ktmall.dao.impl.CartDaoImpl;
import com.ktjiaoyu.ktmall.entity.enums.Cart;
import com.ktjiaoyu.ktmall.service.impl.CartService;
import com.ktjiaoyu.ktmall.vo.CartVO;

import java.util.List;

public class CartServiceImpl implements CartService {
    private CartDao cartDao = new CartDaoImpl();
    @Override
    public List<CartVO> getCartList(String userId) {
        return cartDao.selectByUserId(userId);
    }

    @Override
    public List<CartVO> getItemById(List<String> cartIds) {
        return cartDao.selectByIds(cartIds);
    }

    @Override
    public String addToCart(String userId, String productId, Integer quantity) {
        Cart existingCart = cartDao.selectByUserAndProduct(userId,productId);
        if (existingCart!=null){
            existingCart.setQuantity(existingCart.getQuantity()+quantity);
            if (cartDao.update(existingCart)>0){
                return existingCart.getId();
            }
            return null;
        }
        Cart cart = new Cart();
        cart.setUserId(userId);
        cart.setProductId(productId);
        cart.setQuantity(quantity);
        cart.setSelected(1);
        if (cartDao.insert(cart)>0){
            return cart.getId();
        }
        return null;
    }

    @Override
    public int getCartCount(String userId) {
        return cartDao.countByUserId(userId);
    }
    @Override
    public boolean removeItem(String cartId) {
        return cartDao.deleteById(cartId) > 0;
    }

    @Override
    public boolean removeItems(List<String> cartIds, String userId) {
        return cartDao.deleteByIds(cartIds, userId) > 0;
    }

    // 新增更新选中状态方法
    @Override
    public boolean updateSelected(String cartId, String userId, Integer selected) {
        return cartDao.updateSelectedStatus(cartId, userId, selected) > 0;
    }

    // 新增批量更新选中状态方法
    @Override
    public boolean batchUpdateSelected(List<String> cartIds, String userId, Integer selected) {
        return cartDao.batchUpdateSelectedStatus(cartIds, userId, selected) > 0;
    }

    @Override
    public int update(Cart cart) {
        return cartDao.update(cart);
    }
}
