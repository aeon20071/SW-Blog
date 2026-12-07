package com.sw.blog.interceptor;

import com.sw.blog.common.Constants;
import com.sw.blog.entity.SWBlogUser;
import com.sw.blog.service.SWBlogUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * 后台权限保护（v2.9.0 统一账号体系）：
 * 前后台共用同一账号与登录入口，仅 user_role=1 的管理员可进入后台。
 * - 未登录：跳到统一登录页，登录成功后回跳后台；
 * - 已登录但非管理员（或已被禁言）：返回 403 错误页。
 * 角色与状态每次按库中最新值校验，避免会话里的旧角色越权。
 */
@Component
public class SWBlogAdminInterceptor implements HandlerInterceptor {

    @Autowired
    private SWBlogUserService swBlogUserService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        SWBlogUser sessionUser = session == null
                ? null : (SWBlogUser) session.getAttribute(Constants.USER_SESSION_KEY);
        if (sessionUser == null) {
            response.sendRedirect(request.getContextPath() + "/login?redirect=/admin/toindex");
            return false;
        }
        SWBlogUser latest = swBlogUserService.getUserById(sessionUser.getUserId());
        boolean allowed = latest != null && latest.isAdmin()
                && latest.getUserStatus() != null && latest.getUserStatus() == 0;
        if (!allowed) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return false;
        }
        // 回写最新资料（昵称/头像/角色），后台顶栏展示与库一致
        session.setAttribute(Constants.USER_SESSION_KEY, latest);
        return true;
    }
}
