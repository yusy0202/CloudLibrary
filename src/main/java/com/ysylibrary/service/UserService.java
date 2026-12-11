package com.ysylibrary.service;

import com.ysylibrary.domain.User;
import entity.PageResult;

public interface UserService {
    //通过User的用户账号和用户密码查询用户信息
    User login(User user);

    //新增员工
    void addUser(User user);

    //分页查询员工列表
    PageResult searchUsers(User user, Integer pageNum, Integer pageSize);
}
