package com.ktjiaoyu.ktmall.service.impl.impl;

import com.ktjiaoyu.ktmall.dao.ProductDao;
import com.ktjiaoyu.ktmall.dao.impl.ProductDaoImpl;
import com.ktjiaoyu.ktmall.entity.enums.Product;
import com.ktjiaoyu.ktmall.service.impl.ProductService;

import java.util.List;

public class ProductServiceImpl implements ProductService {
    private final ProductDao productDao =new ProductDaoImpl();
    @Override
    public List<Product> findList(String title, String categoryId, int page, int pageSize,String sortBy,String sortOrder) {
        return productDao.findList(title,categoryId,page,pageSize,sortBy,sortOrder);
    }

    @Override
    public int count(String title, String categoryId) {
        return productDao.count(title,categoryId);
    }

    @Override
    public Product findById(String id) {
        return productDao.findById(id);
    }

    @Override
    public int updateStockAndSales(String id, Integer stock, Integer sales) {
        return productDao.updateStockAndSales(id,stock,sales);
    }

    @Override
    public boolean saveOrUpdate(Product product) {
        if (product.getId() == null){
            return productDao.insert(product)>0;

        }else {
            return productDao.update(product)>0;
        }
    }

    @Override
    public boolean removeById(String id) {
        return productDao.delete(id)>0;
    }

    @Override
    public boolean updateStatus(String id, Integer status) {
        return productDao.updateStatus(id,status)>0;
    }

    @Override
    public List<Product> findOrderBySalesDesc(int m) {
        return productDao.findOrderBySalesDesc(m);
    }

    @Override
    public List<Product> findOrderByCreateTimeDesc(int m) {
        return productDao.findOrderByCreateTimeDesc(m);
    }
}
