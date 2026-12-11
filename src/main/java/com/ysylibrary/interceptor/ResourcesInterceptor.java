package com.ysylibrary.interceptor;

import com.ysylibrary.domain.User;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 资源拦截器
 */
public class ResourcesInterceptor extends HandlerInterceptorAdapter {
    //任意角色都能访问的路径
    private List<String> ignoreUrl;
    public ResourcesInterceptor(List<String> ignoreUrl) {
        this.ignoreUrl = ignoreUrl;
    }
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws
            Exception {
        //获取请求的路径
        String uri = request.getRequestURI();
        //对用户登录的相关请求，放行
        if (uri.indexOf("login") >= 0) {
            return true;
        }
        User user = (User) request.getSession().getAttribute("USER_SESSION");
        //如果用户是已登录状态，判断访问的资源是否有权限
        if (user != null) {
            //如果是管理员，放行所有请求
            if ("admin".equalsIgnoreCase(user.getRole())) {
                return true;
            }
            //如果是普通用户，检查访问的资源是否在允许列表中
            for (String url : ignoreUrl) {
                if (uri.indexOf(url) >= 0) {
                    return true;
                }
            }
            //普通用户无权限访问该资源
            request.setAttribute("msg", "您没有权限访问该资源！");
            request.getRequestDispatcher("/admin/login.jsp").forward(request, response);
            return false;
        }
        //未登录用户，跳转到登录页面
        request.setAttribute("msg", "您还没有登录，请先登录！");
        request.getRequestDispatcher("/admin/login.jsp").forward(request, response);
        return false;
    }
}