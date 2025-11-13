package com.ktjiaoyu.ktmall.service.impl;

import com.ktjiaoyu.ktmall.entity.enums.Region;

import java.util.List;

public interface RegionService {
    //根据id查询
    Region getById(String id);
    //根据父id查询
    List<Region> getByParentId(String parentId);
}
