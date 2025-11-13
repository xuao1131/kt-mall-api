package com.ktjiaoyu.ktmall.dao;

import com.ktjiaoyu.ktmall.entity.enums.Category;

import java.util.List;

public interface CategoryDao {
    public List<Category>findAll();
    //添加分类
    public int insert(Category category);
    //修改分类
    public int update(Category category);
    //删除
    public int delete(Long id);
    //根据父id查询
    List<Category> findCategoryByParentId(String parentId);
}
