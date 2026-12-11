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
    ├── com/ysylibrary/mapper/      # MyBatis XML 映射文件
    ├── jdbc.properties.example     # 数据库配置模板
    └── ...
```

## 核心实现

**1. 借阅状态机由数据库强制约束**

图书状态：`0 在架 / 1 已借出 / 2 归还中 / 3 已下架`。每次状态流转都把源状态写进 `WHERE`，用受影响行数判断是否流转成功：

```sql
UPDATE book SET book_status = '1', book_borrower = #{borrower},
       book_borrowtime = #{borrowTime}, book_returntime = #{returnTime}
 WHERE book_id = #{id} AND book_status = '0'
```

影响行数为 0 即表示该书已被他人借走或已下架，直接拒绝，避免并发下同一本书被重复借出；Controller 按返回码区分「已被借出 / 不存在 / 成功」并给出对应提示。

**2. 归还确认的事务一致性**

图书状态回写与借阅记录插入放在同一 Service 方法的 `@Transactional` 内，记录写入未成功即抛出运行时异常触发整体回滚，避免出现「书已回架但没有借阅记录」的脏数据。

**3. 两层权限控制**

Spring MVC 拦截器负责登录校验与静态资源放行；Service 层按角色收口数据范围——管理员可操作全部图书与记录，普通用户只能归还本人借阅的书、只能查询本人借阅记录，越权操作在服务端拦截，而非仅靠前端隐藏按钮。

## 快速开始

### 1. 初始化数据库

执行 `sql/init.sql` 脚本，创建 `cloudlibrary` 数据库及 `book`、`user`、`record` 三张表，并写入初始管理员账号。

> ⚠️ 脚本开头是 `DROP TABLE IF EXISTS`，会清空已有数据，请勿在已有业务数据的库上直接执行。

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

访问 `http://localhost` 即可打开系统（`tomcat7` 插件默认 80 端口、`contextPath` 为空）。若在 IDEA 中用 SmartTomcat 启动，则为 `http://localhost:8080/cloudlibrary`。

### 4. 默认账号

| 角色 | 账号 | 密码 | 权限 |
| ---- | ---- | ---- | ---- |
| 管理员 | admin@cloudlibrary.com | admin | 图书上架/编辑、确认归还、员工管理、查看全部借阅记录 |
| 普通用户 | reader@cloudlibrary.com | 123456 | 借阅图书、申请归还、查看本人借阅记录 |

> 密码为明文存储，仅用于教学演示，实际项目应使用 BCrypt 等算法加密。
