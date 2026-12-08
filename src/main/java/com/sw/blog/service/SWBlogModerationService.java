/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service;

import com.sw.blog.entity.SWBlogModerationLog;
import com.sw.blog.entity.SWBlogModerationResult;
import com.sw.blog.entity.SWBlogModerationTarget;
import com.sw.blog.entity.SWBlogUser;

import java.util.List;
import java.util.Map;

/** 内容自动审核（v3.5.0）。 */
public interface SWBlogModerationService {

    /** 文章自动审核总开关（含子开关） */
    boolean isPostAutoEnabled();

    /** 评论自动审核总开关（含子开关） */
    boolean isCommentAutoEnabled();

    /** 分析文章内容，不产生副作用 */
    SWBlogModerationResult reviewPost(SWBlogUser author, String title, String content);

    /** 分析评论内容，不产生副作用 */
    SWBlogModerationResult reviewComment(SWBlogUser author, String content);

    /** 记录一次审核决策；审核日志失败不影响发布主流程 */
    void record(String targetType, Long targetId, Long authorId, SWBlogModerationResult result);

    List<SWBlogModerationLog> recentLogs(int limit);

    /** 当前待人工审核的文章与评论 */
    List<SWBlogModerationTarget> pendingTargets(int limit);

    /** 今日通过/待审/拒绝统计 + 当前待审数量 */
    Map<String, Object> stats();
}
