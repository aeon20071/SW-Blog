/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.common;

/** 角色 → 权限点映射表。新增权限只需在这里登记最低角色，调用方不依赖具体数字。 */
public final class SWBlogRolePermissions {

    private SWBlogRolePermissions() {
    }

    public static boolean allows(SWBlogRole role, String permission) {
        if (role == null || permission == null) {
            return false;
        }
        switch (permission) {
            case SWBlogPermission.BACKEND_ACCESS:
            case SWBlogPermission.POST_EDIT_ANY:
            case SWBlogPermission.POST_REVIEW:
            case SWBlogPermission.NOTICE_MANAGE:
            case SWBlogPermission.MEDIA_MANAGE:
                return role.atLeast(SWBlogRole.EDITOR);
            case SWBlogPermission.POST_PUBLISH_DIRECT:
                return role.atLeast(SWBlogRole.AUTHOR);
            case SWBlogPermission.USER_MANAGE:
            case SWBlogPermission.ROLE_ASSIGN:
            case SWBlogPermission.AUDIT_VIEW:
            case SWBlogPermission.ANALYTICS_VIEW:
                return role.atLeast(SWBlogRole.ADMIN);
            case SWBlogPermission.ROLE_ASSIGN_STAFF:
            case SWBlogPermission.SITE_SETTINGS:
            case SWBlogPermission.DATA_BACKUP:
            case SWBlogPermission.MODERATION_MANAGE:
                return role.atLeast(SWBlogRole.WEBMASTER);
            default:
                return false;
        }
    }

    /** 权限点中文名，用于 403 提示与审计详情。 */
    public static String describe(String permission) {
        if (permission == null) {
            return "该操作";
        }
        switch (permission) {
            case SWBlogPermission.BACKEND_ACCESS:
                return "进入管理后台";
            case SWBlogPermission.POST_PUBLISH_DIRECT:
                return "免审发布文章";
            case SWBlogPermission.POST_EDIT_ANY:
                return "编辑他人文章";
            case SWBlogPermission.POST_REVIEW:
                return "审核文章";
            case SWBlogPermission.NOTICE_MANAGE:
                return "管理公告";
            case SWBlogPermission.USER_MANAGE:
                return "管理会员";
            case SWBlogPermission.ROLE_ASSIGN:
                return "分配角色";
            case SWBlogPermission.ROLE_ASSIGN_STAFF:
                return "授予管理级角色";
            case SWBlogPermission.AUDIT_VIEW:
                return "查看审计日志";
            case SWBlogPermission.SITE_SETTINGS:
                return "站点设置";
            case SWBlogPermission.DATA_BACKUP:
                return "数据备份与恢复";
            case SWBlogPermission.MODERATION_MANAGE:
                return "自动审核管理";
            case SWBlogPermission.ANALYTICS_VIEW:
                return "站点数据分析";
            case SWBlogPermission.MEDIA_MANAGE:
                return "媒体库管理";
            default:
                return "该操作";
        }
    }
}
