package com.ktjiaoyu.ktmall.service.impl.impl;

import com.ktjiaoyu.ktmall.dao.AddressDao;
import com.ktjiaoyu.ktmall.dao.impl.AddressDaoImpl;
import com.ktjiaoyu.ktmall.entity.enums.Address;
import com.ktjiaoyu.ktmall.service.impl.AddressService;

import java.util.List;

public class AddressServiceImpl implements AddressService {
    AddressDao addressDao = new AddressDaoImpl();
    @Override
    public List<Address> findByUserId(String userId) {
        return addressDao.findByUserId(userId);
    }

    @Override
    public int insert(Address address) {
        if (address.getIsDefault()==1){
            addressDao.clearDefault();
        }
        return addressDao.insert(address);
    }

    @Override
    public int update(Address address) {
        if (address.getIsDefault()==1){
            addressDao.clearDefault();
        }
        return addressDao.update(address);
    }

    @Override
    public int delete(String addressId) {
        return addressDao.delete(addressId);
    }

}
