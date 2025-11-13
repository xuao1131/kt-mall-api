package com.ktjiaoyu.ktmall.service.impl;

import com.ktjiaoyu.ktmall.entity.enums.User;

/**用户业务服务接口*/
public interface UserService {
    //用户登录
    User login(String username,String password);
    //根据id查询
    User  findById(String id);

    int update(User user);
}
