/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service.impl;

import com.sw.blog.dao.SWBlogSubscriberMapper;
import com.sw.blog.entity.SWBlogSubscriber;
import com.sw.blog.service.SWBlogMailService;
import com.sw.blog.service.SWBlogSiteConfigService;
import com.sw.blog.service.SWBlogSubscriptionService;
import com.sw.blog.util.PatternUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class SWBlogSubscriptionServiceImpl implements SWBlogSubscriptionService {

    private static final Logger logger = LoggerFactory.getLogger(SWBlogSubscriptionServiceImpl.class);

    @Autowired
    private SWBlogSubscriberMapper mapper;
    @Autowired
    private SWBlogMailService mailService;
    @Autowired
    private SWBlogSiteConfigService siteConfigService;

    @Override
    public boolean isEnabled() {
        return "1".equals(siteConfigService.get("subscription_enabled", "0")) && mailService.isConfigured();
    }

    @Override
    public SubscribeResult subscribe(String email) {
        if (email == null || !PatternUtil.isEmail(email.trim())) {
            return SubscribeResult.INVALID_EMAIL;
        }
        email = email.trim().toLowerCase();
        SWBlogSubscriber existing = mapper.selectByEmail(email);
        if (existing != null && existing.getStatus() != null && existing.getStatus() == 1) {
            return SubscribeResult.ALREADY_ACTIVE;
        }
        String token = UUID.randomUUID().toString().replace("-", "");
        try {
            if (existing == null) {
                SWBlogSubscriber s = new SWBlogSubscriber();
                s.setEmail(email);
                s.setToken(token);
                s.setStatus((byte) 0);
                mapper.insert(s);
            } else {
                // 复用记录：重置令牌为待确认状态
                mapper.updateStatus(email, (byte) 0, false);
                // 令牌需要单独刷新：退订后重新订阅用新 token
                refreshToken(email, token);
            }
        } catch (Exception e) {
            logger.warn("订阅登记失败, email={}: {}", email, e.getMessage());
            return SubscribeResult.FAILED;
        }
        String siteUrl = siteConfigService.get("site_url", "http://localhost:8080");
        String siteName = siteConfigService.get("site_name", "SW-Blog");
        String confirmUrl = siteUrl + "/subscribe/confirm?token=" + token;
        String content = "感谢订阅 " + siteName + "！请在 7 天内点击以下链接确认订阅：<br>"
                + "<a href=\"" + confirmUrl + "\">" + confirmUrl + "</a><br>"
                + "如非本人操作，请忽略此邮件。";
        mailService.sendNotification(email, siteName + " 订阅确认", content);
        return SubscribeResult.SUCCESS;
    }

    @Override
    public boolean confirm(String token) {
        if (token == null || token.isEmpty()) {
            return false;
        }
        SWBlogSubscriber s = mapper.selectByToken(token);
        if (s == null) {
            return false;
        }
        return mapper.updateStatus(s.getEmail(), (byte) 1, true) > 0;
    }

    @Override
    public boolean unsubscribe(String token) {
        if (token == null || token.isEmpty()) {
            return false;
        }
        SWBlogSubscriber s = mapper.selectByToken(token);
        if (s == null) {
            return false;
        }
        return mapper.updateStatus(s.getEmail(), (byte) 2, false) > 0;
    }

    @Override
    public void notifyNewPost(Long postId, String title, String summary) {
        if (!isEnabled()) {
            return;
        }
        List<String> emails = mapper.findActiveEmails();
        if (emails == null || emails.isEmpty()) {
            return;
        }
        String siteUrl = siteConfigService.get("site_url", "http://localhost:8080");
        String siteName = siteConfigService.get("site_name", "SW-Blog");
        String content = "<b>" + (title == null ? "新文章" : title) + "</b> 已发布。<br>"
                + (summary == null ? "" : summary + "<br>")
                + "<a href=\"" + siteUrl + "/detail/" + postId + "\">阅读原文</a>";
        for (String email : emails) {
            mailService.sendNotification(email, siteName + " 新文章：" + title, content);
        }
        logger.info("新文章订阅通知已投递, postId={}, 订阅者={}", postId, emails.size());
    }

    /** 退订后重新订阅时刷新令牌：通过删除旧记录再插入的新方式由调用方保证简单，这里用直写 SQL 更新 */
    private void refreshToken(String email, String token) {
        mapper.updateToken(email, token);
    }
}
