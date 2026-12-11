package com.ysylibrary.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.ysylibrary.domain.User;
import com.ysylibrary.mapper.UserMapper;
import com.ysylibrary.service.UserService;
import entity.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserServiceImpl implements UserService {
    //注入userMapper
    @Autowired
    private UserMapper userMapper;
    //通过User的用户账号和用户密码查询用户信息
    @Override
    public User login(User user) {
        return userMapper.login(user);
    }

    //新增员工
    @Override
    public void addUser(User user) {
        //检查邮箱是否已被注册
        User existing = userMapper.findByEmail(user.getEmail());
        if (existing != null) {
            throw new RuntimeException("该邮箱已被注册！");
        }
        //设置默认状态为正常
        user.setStatus("0");
        userMapper.addUser(user);
    }

    //分页查询员工列表
    @Override
    public PageResult searchUsers(User user, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        Page<User> page = userMapper.searchUsers(user);
        return new PageResult(page.getTotal(), page.getResult());
    }
}
