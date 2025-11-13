package com.ktjiaoyu.ktmall.service.impl;

import com.ktjiaoyu.ktmall.entity.enums.Category;

import java.util.List;

public interface CategoryService {
    //所以分类
    public List<Category> findAll();
    //树形解构分类
    public List<Category> findTree();

    boolean saveOrUpdate(Category category);

    //删除
    boolean removeById(Long id);
    List<Category> findCategoryByParentId(String parentId);



}
