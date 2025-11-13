package com.ktjiaoyu.ktmall.dao.impl;

import com.ktjiaoyu.ktmall.dao.BaseDao;
import com.ktjiaoyu.ktmall.dao.RegionDao;
import com.ktjiaoyu.ktmall.entity.enums.Region;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RegionDaoImpl extends BaseDao implements RegionDao {
    @Override
    public Region getById(String id) {
        String sql="SELECT * FROM kt_region WHERE id=?";
        try {
            return executeQuery(sql,rs->{
                Region region=null;
                try {
                    while (rs.next()){
                        region=new Region();
                        region=readRegion(rs);
                    }
                }catch (SQLException e){
                    e.printStackTrace();
                }
                return region;
            },id);
        }catch (SQLException e){
            throw new RuntimeException();
        }
    }

    @Override
    public List<Region> getByParentId(String parentId) {
        String sql="SELECT * FROM kt_region WHERE parent_id=?";
        try {
            return executeQuery(sql,rs->{
                List<Region> list=new ArrayList<>();
                try {
                    while (rs.next()){
                        list.add(readRegion(rs));
                    }
                }catch (SQLException e){
                    e.printStackTrace();
                }
                return list;
            },parentId);
        }catch (SQLException e){
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    private Region readRegion(ResultSet rs) throws SQLException{
        Region region =new Region();
        region.setId(rs.getString("id"));
        region.setCreateBy(rs.getString("create_by"));
        region.setCreateTime(rs.getString("create_time"));
        region.setDeleteFlag(rs.getString("delete_flag"));
        region.setUpdateBy(rs.getString("update_by"));
        region.setUpdateTime(rs.getString("update_time"));
        region.setAdCode(rs.getString("ad_code"));
        region.setCenter(rs.getString("center"));
        region.setCityCode(rs.getString("city_code"));
        region.setLevel(rs.getString("level"));
        region.setName(rs.getString("name"));
        region.setOrderName(rs.getString("order_num"));
        region.setParentId(rs.getString("parent_id"));
        region.setPath(rs.getString("path"));
        return region;
    }
}
