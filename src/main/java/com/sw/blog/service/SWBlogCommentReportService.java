/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service;

import com.sw.blog.entity.SWBlogCommentReport;

import java.util.List;

/** 评论举报（v3.2.0 P1 评论治理）。 */
public interface SWBlogCommentReportService {
    /** 举报，返回 false 表示重复举报或参数非法 */
    boolean report(Long commentId, Long reporterId, String reason);

    List<SWBlogCommentReport> findByStatus(Byte status, Integer limit);

    int countPending();

    /** status: 1=处理（删评论） 2=忽略 */
    boolean handle(Long reportId, Byte status);
}
