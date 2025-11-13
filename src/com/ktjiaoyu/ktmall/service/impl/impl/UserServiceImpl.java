package com.ktjiaoyu.ktmall.service.impl.impl;

import com.ktjiaoyu.ktmall.dao.UserDao;
import com.ktjiaoyu.ktmall.dao.impl.UserDaoImpl;
import com.ktjiaoyu.ktmall.entity.enums.User;
import com.ktjiaoyu.ktmall.service.impl.UserService;

public class UserServiceImpl implements UserService {
    UserDao userDao = new UserDaoImpl();
    @Override
    public User login(String username, String password) {
        User user = userDao.findByUsername(username);
        if (user!=null&&user.getPassword().equals(password)){
            return user;
        }
        return null;
    }

    @Override
    public User findById(String id) {
        return userDao.findById(id);
    }
    @Override
    public int update(User user) {
        return userDao.update(user);
    }
}
