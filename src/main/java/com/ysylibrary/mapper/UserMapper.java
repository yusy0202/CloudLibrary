package com.ysylibrary.mapper;

import com.github.pagehelper.Page;
import com.ysylibrary.domain.User;
import org.apache.ibatis.annotations.*;

public interface UserMapper {
    @Select("select * from user where user_email=#{email} AND user_password=#{password} AND user_status!='1'")
    @Results(id = "userMap",value = {
            @Result(id = true,column = "user_id",property = "id"),
            @Result(column = "user_name",property = "name"),
            @Result(column = "user_password",property = "password"),
            @Result(column = "user_email",property = "email"),
            @Result(column = "user_role",property = "role"),
            @Result(column = "user_status",property = "status")
    })
    User login(User user);

    //新增员工
    @Insert("insert into user(user_name, user_email, user_password, user_role, user_status) values(#{name}, #{email}, #{password}, #{role}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void addUser(User user);

    //根据邮箱查询用户（用于查重）
    @Select("select * from user where user_email = #{email}")
    @ResultMap("userMap")
    User findByEmail(String email);

    //分页查询员工列表
    @Select({"<script>" +
            "SELECT * FROM user WHERE user_status != '1'" +
            "<if test=\"name != null and name != ''\">AND user_name LIKE CONCAT('%',#{name},'%')</if>" +
            "<if test=\"email != null and email != ''\">AND user_email LIKE CONCAT('%',#{email},'%')</if>" +
            "ORDER BY user_id ASC" +
            "</script>"
    })
    @ResultMap("userMap")
    Page<User> searchUsers(User user);
}
