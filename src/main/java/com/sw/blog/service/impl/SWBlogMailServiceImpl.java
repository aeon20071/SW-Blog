/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service.impl;

import com.sw.blog.service.SWBlogMailService;
import com.sw.blog.service.SWBlogSiteConfigService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import javax.mail.internet.MimeMessage;
import java.util.Properties;

/** 邮件兜底：每次发送按站点配置动态构建 JavaMailSender，配置改动即时生效。 */
@Service
public class SWBlogMailServiceImpl implements SWBlogMailService {

    private static final Logger logger = LoggerFactory.getLogger(SWBlogMailServiceImpl.class);

    @Autowired
    private SWBlogSiteConfigService siteConfigService;

    @Override
    public boolean isConfigured() {
        if (!"1".equals(siteConfigService.get("mail_enabled", "0"))) {
            return false;
        }
        return !siteConfigService.get("mail_host", "").trim().isEmpty()
                && !siteConfigService.get("mail_username", "").trim().isEmpty()
                && !siteConfigService.get("mail_password", "").trim().isEmpty();
    }

    @Override
    public void sendNotification(String to, String subject, String content) {
        if (!isConfigured() || to == null || to.trim().isEmpty()) {
            return;
        }
        try {
            JavaMailSenderImpl sender = new JavaMailSenderImpl();
            sender.setHost(siteConfigService.get("mail_host", ""));
            int port = parseInt(siteConfigService.get("mail_port", "465"), 465);
            sender.setPort(port);
            sender.setUsername(siteConfigService.get("mail_username", ""));
            sender.setPassword(siteConfigService.get("mail_password", ""));
            sender.setDefaultEncoding("UTF-8");
            boolean ssl = "1".equals(siteConfigService.get("mail_ssl", "1"));
            Properties props = sender.getJavaMailProperties();
            props.put("mail.transport.protocol", "smtp");
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", ssl ? "false" : "true");
            if (ssl) {
                props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
                props.put("mail.smtp.ssl.enable", "true");
            }
            props.put("mail.smtp.connectiontimeout", "5000");
            props.put("mail.smtp.timeout", "5000");

            MimeMessage message = sender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            String from = siteConfigService.get("mail_from", "");
            helper.setFrom(from.isEmpty() ? sender.getUsername() : from);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(buildHtml(content), true);
            sender.send(message);
        } catch (Exception e) {
            // 邮件是兜底通道，失败不影响站内通知主链路
            logger.warn("邮件兜底发送失败, to={}: {}", to, e.getMessage());
        }
    }

    private String buildHtml(String content) {
        String siteName = siteConfigService.get("site_name", "SW-Blog");
        String safe = content == null ? "" : content.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        return "<div style='font-family:system-ui,sans-serif;line-height:1.7;color:#1f2937'>"
                + "<h2 style='color:#6038A1'>" + siteName + " 站内通知</h2>"
                + "<p>" + safe + "</p>"
                + "<hr><p style='font-size:12px;color:#6b7280'>此邮件由系统自动发送，请勿直接回复。"
                + "© 2026 aeon20071</p></div>";
    }

    private int parseInt(String raw, int fallback) {
        try {
            return Integer.parseInt(raw.trim());
        } catch (Exception e) {
            return fallback;
        }
    }
}
