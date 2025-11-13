package com.ktjiaoyu.ktmall.dao;

import com.ktjiaoyu.ktmall.entity.enums.User;

public interface UserDao {
    User findByUsername(String username);
    User findById(String id);
    int update(User user);
}
