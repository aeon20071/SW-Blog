/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.interceptor;

import com.sw.blog.common.Constants;
import com.sw.blog.entity.SWBlogUser;
import com.sw.blog.service.SWBlogUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * SW-Blog系统身份验证拦截器
 *
 * @author 13
 * @qq交流群 719099151
 * @email 2449207463@qq.com
 * @link https://github.com/aeon20071/SW-Blog
 */
@Component
public class SWBlogLoginInterceptor implements HandlerInterceptor {

    @Autowired
    private SWBlogUserService swBlogUserService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object o) throws Exception {
        Object sessionUser = request.getSession().getAttribute(Constants.USER_SESSION_KEY);
        if (sessionUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        // v3.1.0：会话期间被封禁或软删除的账号立即失效，不等待会话超时
        SWBlogUser latest = swBlogUserService.getUserById(((SWBlogUser) sessionUser).getUserId());
        if (latest == null || latest.isSoftDeleted() || latest.isBanned()) {
            request.getSession().removeAttribute(Constants.USER_SESSION_KEY);
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        return true;
    }

    @Override
    public void postHandle(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, Object o, ModelAndView modelAndView) throws Exception {
    }

    @Override
    public void afterCompletion(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, Object o, Exception e) throws Exception {

    }
}
