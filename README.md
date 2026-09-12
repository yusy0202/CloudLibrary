# 云图书馆管理系统（CloudLibrary）

基于 SSM（Spring + Spring MVC + MyBatis）架构实现的图书借阅管理系统，面向管理员与普通用户两类角色，提供图书上架、借阅、归还、确认归还全流程管理，以及借阅记录查询与员工账号管理功能。

## 功能特性

- **图书管理**：新增、编辑、条件搜索、最新上架、分页展示
- **借阅流程**：借阅图书、归还申请、管理员确认归还（图书状态机：在架 → 已借出 → 归还中 → 在架）
- **借阅记录**：借阅历史分页查询
- **员工管理**：账号新增（邮箱查重）、分页列表
- **权限控制**：登录拦截 + 角色鉴权，管理员可全局操作，普通用户仅能操作本人借阅记录

## 技术栈

- 后端：Java 8、Spring 5（Spring MVC / Spring JDBC / Spring 事务）、MyBatis、PageHelper 分页插件
- 数据库：MySQL、Druid 连接池
- 前端：JSP、JSTL、Bootstrap、jQuery
- 构建部署：Maven、Tomcat

## 项目结构

```
cloudlibrary
├── sql/init.sql                    # 数据库初始化脚本
├── src/main/java/com/itheima
│   ├── controller/                 # 控制层：Book / Record / User
│   ├── domain/                     # 实体类：Book / Record / User
│   ├── mapper/                     # 数据访问层（注解 + XML 混合 SQL）
│   ├── service/                    # 业务接口与实现
│   ├── config/                     # Spring / MyBatis / 数据源配置
│   └── interceptor/                # 登录拦截与权限校验
└── src/main/resources
    ├── com.itheima.mapper/         # MyBatis XML 映射文件
    ├── jdbc.properties.example     # 数据库配置模板
    └── ...
```

## 快速开始

### 1. 初始化数据库

执行 `sql/init.sql` 脚本，创建 `cloudlibrary` 数据库及 `book`、`user`、`record` 三张表，并写入初始管理员账号。

### 2. 配置数据库连接

复制模板文件并填入真实的数据库连接信息：

```bash
cp src/main/resources/jdbc.properties.example src/main/resources/jdbc.properties
```

### 3. 运行项目

使用 Maven 启动 Tomcat：

```bash
mvn tomcat7:run
```

访问 `http://localhost` 即可打开系统。

### 4. 默认账号

| 角色 | 账号 | 密码 |
| ---- | ---- | ---- |
| 管理员 | admin@cloudlibrary.com | admin |
