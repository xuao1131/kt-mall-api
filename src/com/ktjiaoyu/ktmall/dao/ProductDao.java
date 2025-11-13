package com.ktjiaoyu.ktmall.dao;

import com.ktjiaoyu.ktmall.entity.enums.Product;

import java.util.List;

public interface ProductDao {
    //根据ID查询商品
    Product findById(String id);
    //更新商品库存和数量
    int updateStockAndSales(String id,Integer stock,Integer sales);
    //分页查询和总数
    public List<Product> findList(String title, String categoryId, int page, int pageSize,String sortBy,String sortOrder);
    public int count(String title,String categoryId);
    //根据ID查询商品
    //新增商品
    public int insert(Product product);
    //修改商品
    public int update(Product product);
    //删除分类
    int delete(String id);
    //修改商品状态
    int updateStatus(String id,Integer status);
    //获取热门商品
    List<Product> findOrderBySalesDesc(int m);
    //获取新品列表
    List<Product> findOrderByCreateTimeDesc(int m);

}
