-- 云图书馆管理系统数据库初始化脚本
-- 数据库：cloudlibrary

CREATE DATABASE IF NOT EXISTS cloudlibrary DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE cloudlibrary;

-- 图书表
DROP TABLE IF EXISTS book;
CREATE TABLE book (
    book_id         INT PRIMARY KEY AUTO_INCREMENT COMMENT '图书编号',
    book_name       VARCHAR(100) NOT NULL COMMENT '图书名称',
    book_isbn       VARCHAR(50)  COMMENT 'ISBN编号',
    book_press      VARCHAR(100) COMMENT '出版社',
    book_author     VARCHAR(50)  COMMENT '作者',
    book_pagination INT          COMMENT '页数',
    book_price      DOUBLE       COMMENT '价格',
    book_uploadtime VARCHAR(20)  COMMENT '上架时间',
    book_status     VARCHAR(2)   DEFAULT '0' COMMENT '状态：0在架 1已借出 2归还中 3已下架',
    book_borrower   VARCHAR(50)  COMMENT '借阅人',
    book_borrowtime VARCHAR(20)  COMMENT '借阅时间',
    book_returntime VARCHAR(20)  COMMENT '预计归还时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图书表';

-- 用户表
DROP TABLE IF EXISTS user;
CREATE TABLE user (
    user_id       INT PRIMARY KEY AUTO_INCREMENT COMMENT '用户id',
    user_name     VARCHAR(50)  NOT NULL COMMENT '用户名称',
    user_password VARCHAR(100) NOT NULL COMMENT '用户密码',
    user_email    VARCHAR(100) NOT NULL COMMENT '用户邮箱（登录账号）',
    user_role     VARCHAR(20)  DEFAULT 'user' COMMENT '角色：admin管理员 user普通用户',
    user_status   VARCHAR(2)   DEFAULT '0' COMMENT '状态：0正常 1禁用'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 借阅记录表
DROP TABLE IF EXISTS record;
CREATE TABLE record (
    record_id         INT PRIMARY KEY AUTO_INCREMENT COMMENT '记录id',
    record_bookname   VARCHAR(100) COMMENT '图书名称',
    record_bookisbn   VARCHAR(50)  COMMENT '图书ISBN',
    record_borrower   VARCHAR(50)  COMMENT '借阅人',
    record_borrowtime VARCHAR(20)  COMMENT '借阅时间',
    record_remandtime VARCHAR(20)  COMMENT '归还时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='借阅记录表';

-- 初始账号（管理员 + 普通用户）
-- 注意：密码为明文存储，仅用于教学演示，生产环境需使用加密（如 BCrypt）存储
INSERT INTO user (user_name, user_password, user_email, user_role, user_status)
VALUES ('admin', 'admin', 'admin@cloudlibrary.com', 'admin', '0');

INSERT INTO user (user_name, user_password, user_email, user_role, user_status)
VALUES ('reader', '123456', 'reader@cloudlibrary.com', 'user', '0');
