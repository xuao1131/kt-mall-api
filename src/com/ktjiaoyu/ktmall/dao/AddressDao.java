package com.ktjiaoyu.ktmall.dao;

import com.ktjiaoyu.ktmall.entity.enums.Address;

import java.util.List;

public interface AddressDao {
    //根据userId获取地址列表
    List<Address> findByUserId(String userId);
    //添加
    int insert(Address address);
    //修改
    int update(Address address);
    //删除
    int delete(String addressId);
    //默认地址
    int clearDefault();
}