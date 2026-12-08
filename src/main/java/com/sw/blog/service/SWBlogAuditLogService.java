/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service;

import com.sw.blog.entity.SWBlogAuditLog;

import javax.servlet.http.HttpSession;
import java.util.List;

/** 敏感操作审计（v3.0.0）。 */
public interface SWBlogAuditLogService {

    /** 记录一条操作；未登录时操作人记为「系统」。 */
    void record(HttpSession session, String ip, String action, String targetType, Long targetId, String detail);

    List<SWBlogAuditLog> getRecent(int limit);
}
