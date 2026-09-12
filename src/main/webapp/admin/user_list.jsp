<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <meta charset="utf-8">
    <meta http-equiv="Cache-Control" content="no-cache, no-store, must-revalidate">
    <meta http-equiv="Pragma" content="no-cache">
    <meta http-equiv="Expires" content="0">
    <title>员工管理</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/bootstrap.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/AdminLTE.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/pagination.css">
    <script src="${pageContext.request.contextPath}/js/jquery.min.js"></script>
    <script src="${pageContext.request.contextPath}/js/bootstrap.js"></script>
    <script src="${pageContext.request.contextPath}/js/pagination.js"></script>
    <script src="${pageContext.request.contextPath}/js/my.js?v=4"></script>
    <style>
        .add-form { margin: 15px 0; padding: 15px; background: #f9f9f9; border: 1px solid #ddd; border-radius: 4px; }
        .add-form .form-group { margin-bottom: 10px; }
        .add-form label { width: 80px; text-align: right; margin-right: 10px; }
        .add-form input, .add-form select { width: 200px; padding: 4px 8px; }
    </style>
</head>
<body class="hold-transition skin-red sidebar-mini">
<div class="box-header with-border">
    <h3 class="box-title">员工管理</h3>
    <c:if test="${not empty sessionScope.msg}">
        <span style="color: green; font-size: 16px; font-weight: bold; margin-left: 20px;">${sessionScope.msg}</span>
        <c:remove var="msg" scope="session" />
    </c:if>
</div>
<div class="box-body">
    <!-- 添加员工表单 -->
    <div class="add-form">
        <h4 style="margin-top:0;margin-bottom:15px;">添加员工</h4>
        <form action="${pageContext.request.contextPath}/user/addUser" method="post" onsubmit="return validateForm()">
            <div class="form-group">
                <label>姓名：</label>
                <input type="text" name="name" id="userName" required placeholder="请输入员工姓名">
            </div>
            <div class="form-group">
                <label>邮箱：</label>
                <input type="email" name="email" id="userEmail" required placeholder="请输入邮箱（登录账号）">
            </div>
            <div class="form-group">
                <label>密码：</label>
                <input type="password" name="password" id="userPassword" required placeholder="请输入密码">
            </div>
            <div class="form-group">
                <label>角色：</label>
                <select name="role" id="userRole">
                    <option value="user">普通用户</option>
                    <option value="admin">管理员</option>
                </select>
            </div>
            <div class="form-group">
                <label>&nbsp;</label>
                <button type="submit" class="btn btn-primary">添加员工</button>
                <button type="reset" class="btn btn-default">重置</button>
            </div>
        </form>
    </div>

    <!-- 员工查询 -->
    <div class="box-tools pull-right">
        <div class="has-feedback">
            <form action="${pageContext.request.contextPath}/user/list" method="post">
                姓名：<input name="name" value="${search.name}">&nbsp&nbsp&nbsp&nbsp
                邮箱：<input name="email" value="${search.email}">&nbsp&nbsp&nbsp&nbsp
                <button class="btn btn-default" type="submit">查询</button>
            </form>
        </div>
    </div>

    <!-- 员工列表 -->
    <div class="table-box">
        <table id="dataList" class="table table-bordered table-striped table-hover dataTable text-center">
            <thead>
            <tr>
                <th class="sorting_asc">员工ID</th>
                <th class="sorting">姓名</th>
                <th class="sorting">邮箱（账号）</th>
                <th class="sorting">角色</th>
                <th class="sorting">状态</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach items="${pageResult.rows}" var="u">
                <tr>
                    <td>${u.id}</td>
                    <td>${u.name}</td>
                    <td>${u.email}</td>
                    <td>
                        <c:if test="${u.role == 'admin' or u.role == 'ADMIN'}">
                            <span class="label label-primary">管理员</span>
                        </c:if>
                        <c:if test="${u.role != 'admin' and u.role != 'ADMIN'}">
                            <span class="label label-info">普通用户</span>
                        </c:if>
                    </td>
                    <td>
                        <c:if test="${u.status == '0'}">
                            <span class="label label-success">正常</span>
                        </c:if>
                        <c:if test="${u.status == '1'}">
                            <span class="label label-danger">禁用</span>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
        <div id="pagination" class="pagination"></div>
    </div>
</div>
<script>
    function validateForm() {
        var name = document.getElementById('userName').value.trim();
        var email = document.getElementById('userEmail').value.trim();
        var password = document.getElementById('userPassword').value.trim();
        if (!name || !email || !password) {
            alert('请填写完整的员工信息！');
            return false;
        }
        return true;
    }

    /*分页插件展示的总页数*/
    pageargs.total = Math.ceil(${pageResult.total}/pageargs.pagesize);
    /*分页插件当前的页码*/
    pageargs.cur = ${pageNum}
    /*分页插件页码变化时将跳转到的服务器端的路径*/
    pageargs.gourl = "${gourl}"
    /*保存搜索框中的搜索条件，页码变化时携带之前的搜索条件*/
    userVO.name = "${search.name}"
    userVO.email = "${search.email}"
    /*分页效果*/
    pagination(pageargs);
</script>
</body>
</html>
