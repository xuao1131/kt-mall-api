package com.ktjiaoyu.ktmall.dao;

import com.ktjiaoyu.ktmall.entity.enums.Region;

import java.util.List;

public interface RegionDao {
    //根据id查询
    Region getById(String id);
    //根据父id查询
    List<Region> getByParentId(String parentId);
}
