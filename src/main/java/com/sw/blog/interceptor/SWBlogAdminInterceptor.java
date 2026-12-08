/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.interceptor;

import com.sw.blog.common.Constants;
import com.sw.blog.common.SWBlogPermission;
import com.sw.blog.common.SWBlogRolePermissions;
import com.sw.blog.entity.SWBlogUser;
import com.sw.blog.service.SWBlogUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * 后台权限保护（v3.0.0 账号权限分级）：
 * - 编辑及以上才能进入后台，未登录跳统一登录页；
 * - 后台路由按权限点二次校验：内容审核 / 公告管理给编辑，会员与角色、审计给管理员；
 * - 角色与状态每次按库中最新值校验，避免会话里的旧角色越权；
 * - 回写最新资料到 session，供顶栏与模板展示最新角色。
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
        if (latest == null || latest.isSoftDeleted() || !latest.canEnterAdmin()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return false;
        }

        String path = request.getRequestURI().substring(request.getContextPath().length());
        String required = requiredPermission(path);
        if (required != null && !latest.hasPermission(required)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return false;
        }

        session.setAttribute(Constants.USER_SESSION_KEY, latest);
        return true;
    }

    /** 后台路由 → 权限点；未列出的路由只要求能进入后台。 */
    private String requiredPermission(String path) {
        if (path.startsWith("/admin/toUserAdmin") || path.startsWith("/admin/changeUserState/")
                || path.startsWith("/admin/changeUserStatus/") || path.startsWith("/admin/deluser/")
                || path.startsWith("/admin/changeUserRole/")) {
            return SWBlogPermission.USER_MANAGE;
        }
        if (path.startsWith("/admin/auditLog")) {
            return SWBlogPermission.AUDIT_VIEW;
        }
        if (path.startsWith("/admin/toBlogs") || path.startsWith("/admin/changPost")
                || path.startsWith("/admin/approveAll")) {
            return SWBlogPermission.POST_REVIEW;
        }
        if (path.startsWith("/admin/addTitle") || path.startsWith("/admin/delTile/")) {
            return SWBlogPermission.NOTICE_MANAGE;
        }
        // v3.2.0 P1：评论审核 / 举报处理给编辑及以上；站点配置仅站长
        if (path.startsWith("/admin/toComments") || path.startsWith("/admin/toReports")
                || path.startsWith("/admin/auditComment/") || path.startsWith("/admin/handleReport/")) {
            return SWBlogPermission.POST_REVIEW;
        }
        if (path.startsWith("/admin/toSiteSettings") || path.startsWith("/admin/saveSiteConfig")) {
            return SWBlogPermission.SITE_SETTINGS;
        }
        // v3.4.0 P2：数据备份与恢复仅站长
        if (path.startsWith("/admin/toBackup") || path.startsWith("/admin/backup")
                || path.startsWith("/admin/restore") || path.startsWith("/admin/snapshot")) {
            return SWBlogPermission.DATA_BACKUP;
        }
        // v3.5.0：自动审核规则、日志与待审重审仅站长
        if (path.startsWith("/admin/toModeration") || path.startsWith("/admin/saveModerationConfig")
                || path.startsWith("/admin/recheckPending")) {
            return SWBlogPermission.MODERATION_MANAGE;
        }
        // v3.7.0 P1：数据分析给管理员及以上，媒体库给编辑及以上
        if (path.startsWith("/admin/toAnalytics") || path.startsWith("/admin/analytics")) {
            return SWBlogPermission.ANALYTICS_VIEW;
        }
        if (path.startsWith("/admin/toMedia") || path.startsWith("/admin/media")
                || path.startsWith("/admin/uploadMedia")) {
            return SWBlogPermission.MEDIA_MANAGE;
        }
        return SWBlogPermission.BACKEND_ACCESS;
    }
}
