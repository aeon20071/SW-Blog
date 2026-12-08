/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service;

/** 读者邮件订阅（v3.7.0 P1）。 */
public interface SWBlogSubscriptionService {

    /** 站点是否开启了订阅（依赖邮件兜底） */
    boolean isEnabled();

    /** 提交订阅：返回确认邮件发送结果枚举 */
    SubscribeResult subscribe(String email);

    /** 用令牌确认订阅 */
    boolean confirm(String token);

    /** 一键退订（令牌即退订链接） */
    boolean unsubscribe(String token);

    /** 新文章发布时通知所有已确认订阅者 */
    void notifyNewPost(Long postId, String title, String summary);

    enum SubscribeResult {
        SUCCESS, INVALID_EMAIL, ALREADY_ACTIVE, DISABLED, FAILED
    }
}
