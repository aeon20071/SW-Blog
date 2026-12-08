/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** 浏览记录与阅读量防刷（v3.2.0 P1）。 */
public interface SWBlogPostViewService {
    /**
     * 尝试记一次有效浏览：同一访客当天重复访问不重复计数。
     * 返回 true 表示本次为有效新浏览（调用方据此自增 post_views）。
     */
    boolean registerView(Long postId, HttpServletRequest request, HttpServletResponse response);

    int countUniqueVisitors(Long postId);
}
