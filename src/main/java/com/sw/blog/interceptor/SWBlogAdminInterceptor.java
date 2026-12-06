package com.sw.blog.interceptor;

import com.sw.blog.common.Constants;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * 后台登录保护（v1.8.0）：前台头像菜单里的「后台管理」入口先落到后台登录页，
 * 登录成功后 session 里写入管理员标识，其余后台页面才允许访问。
 */
@Component
public class SWBlogAdminInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute(Constants.ADMIN_SESSION_KEY) == null) {
            response.sendRedirect(request.getContextPath() + "/admin/toAdmin");
            return false;
        }
        return true;
    }
}
