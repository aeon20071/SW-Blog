/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.common;

/** 权限点常量（v3.0.0）：角色只是默认权限集合，业务判断一律问「有没有这项能力」。 */
public final class SWBlogPermission {

    /** 进入管理后台（编辑及以上） */
    public static final String BACKEND_ACCESS = "backend.access";
    /** 发布文章时免审核（认证作者及以上） */
    public static final String POST_PUBLISH_DIRECT = "post.publish.direct";
    /** 编辑他人的文章（编辑及以上） */
    public static final String POST_EDIT_ANY = "post.edit.any";
    /** 审核文章、一键通过（编辑及以上） */
    public static final String POST_REVIEW = "post.review";
    /** 公告 / 分类管理（编辑及以上） */
    public static final String NOTICE_MANAGE = "notice.manage";
    /** 会员禁言、封禁、删除（管理员及以上） */
    public static final String USER_MANAGE = "user.manage";
    /** 分配角色（管理员及以上，且只能分配低于自己的等级） */
    public static final String ROLE_ASSIGN = "role.assign";
    /** 授予编辑 / 管理员等管理级角色（仅站长） */
    public static final String ROLE_ASSIGN_STAFF = "role.assign.staff";
    /** 查看操作审计日志（管理员及以上） */
    public static final String AUDIT_VIEW = "audit.view";
    /** 站点设置（仅站长，保留权限点供后续扩展） */
    public static final String SITE_SETTINGS = "site.settings";
    /** 数据备份与恢复（仅站长，v3.4.0 P2） */
    public static final String DATA_BACKUP = "data.backup";
    /** 自动审核规则与审核日志（仅站长，v3.5.0） */
    public static final String MODERATION_MANAGE = "moderation.manage";
    /** 站点数据分析（管理员及以上，v3.7.0 P1） */
    public static final String ANALYTICS_VIEW = "analytics.view";
    /** 媒体库管理（编辑及以上，v3.7.0 P1） */
    public static final String MEDIA_MANAGE = "media.manage";

    private SWBlogPermission() {
    }
}
