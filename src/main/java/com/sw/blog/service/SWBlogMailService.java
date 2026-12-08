/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service;

/** 站内通知的邮件兜底（v3.4.0 P2）。 */
public interface SWBlogMailService {

    /** 站点是否开启了邮件兜底且 SMTP 参数齐全。 */
    boolean isConfigured();

    /** 给指定邮箱发一封通知邮件；失败只记录日志，不影响站内主流程。 */
    void sendNotification(String to, String subject, String content);
}
