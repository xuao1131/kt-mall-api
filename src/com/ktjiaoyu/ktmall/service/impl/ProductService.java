package com.ktjiaoyu.ktmall.service.impl;

import com.ktjiaoyu.ktmall.entity.enums.Product;

import java.util.List;

public interface ProductService {
    Product findById(String id);
    //更新商品库存和数量
    int updateStockAndSales(String id,Integer stock,Integer sales);
    //分页查询和总数
    //分页查询和总数
    List<Product> findList(String title, String categoryId, int page, int pageSize,String sortBy,String sortOrder);
    int count(String title,String categoryId);
    //新增和修改商品
    boolean saveOrUpdate(Product product);
    //根据ID删除商品
    boolean removeById(String id);
    //修改商品状态
    boolean updateStatus(String id,Integer status);

    List<Product> findOrderBySalesDesc(int m);
    List<Product> findOrderByCreateTimeDesc(int m);
}
