package com.ktjiaoyu.ktmall.service.impl;

import com.ktjiaoyu.ktmall.entity.enums.Address;

import java.util.List;

public interface AddressService {
    List<Address> findByUserId(String userId);
    int insert(Address address);
    int update(Address address);
    int delete( String addressId);
}
