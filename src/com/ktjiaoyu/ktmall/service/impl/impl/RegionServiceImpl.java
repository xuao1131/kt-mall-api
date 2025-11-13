package com.ktjiaoyu.ktmall.service.impl.impl;

import com.ktjiaoyu.ktmall.dao.RegionDao;
import com.ktjiaoyu.ktmall.dao.impl.RegionDaoImpl;
import com.ktjiaoyu.ktmall.entity.enums.Region;
import com.ktjiaoyu.ktmall.service.impl.RegionService;

import java.util.List;

public class RegionServiceImpl implements RegionService {
    private RegionDao regionDao=new RegionDaoImpl();
    @Override
    public Region getById(String id) {
        return regionDao.getById(id);
    }

    @Override
    public List<Region> getByParentId(String parentId) {
        return regionDao.getByParentId(parentId);
    }
}
