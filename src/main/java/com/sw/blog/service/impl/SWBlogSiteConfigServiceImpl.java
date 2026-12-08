/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service.impl;

import com.sw.blog.dao.SWBlogSiteConfigMapper;
import com.sw.blog.entity.SWBlogSiteConfig;
import com.sw.blog.service.SWBlogSiteConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class SWBlogSiteConfigServiceImpl implements SWBlogSiteConfigService {

    @Autowired
    private SWBlogSiteConfigMapper mapper;

    private volatile Map<String, String> cache = Collections.emptyMap();

    private static final Map<String, String> DEFAULTS = new LinkedHashMap<>();
    static {
        DEFAULTS.put("site_name", "SW-Blog");
        DEFAULTS.put("site_subtitle", "软件协会官方博客");
        DEFAULTS.put("site_description", "信息学院软件协会官方博客，记录技术分享、活动回顾与协会成长");
        DEFAULTS.put("site_keywords", "软件协会,SW-Blog,Java,Spring Boot,技术分享,校园博客");
        DEFAULTS.put("footer_text", "信息学院软件协会官方博客");
        DEFAULTS.put("icp_no", "");
        DEFAULTS.put("comment_audit", "0");
        DEFAULTS.put("sensitive_words", "广告,兼职,刷单,加群,博彩,赌博,代考,代写");
        // v3.4.0 邮件兜底：默认关闭，站长为 SMTP 配置后才生效
        DEFAULTS.put("mail_enabled", "0");
        DEFAULTS.put("mail_host", "");
        DEFAULTS.put("mail_port", "465");
        DEFAULTS.put("mail_username", "");
        DEFAULTS.put("mail_password", "");
        DEFAULTS.put("mail_from", "");
        DEFAULTS.put("mail_ssl", "1");
    }

    @PostConstruct
    @Override
    public void reload() {
        Map<String, String> map = new LinkedHashMap<>(DEFAULTS);
        try {
            for (SWBlogSiteConfig c : mapper.findAll()) {
                if (c.getConfigValue() != null) {
                    map.put(c.getConfigKey(), c.getConfigValue());
                }
            }
        } catch (Exception ignored) {
            // 数据库尚未迁移时静默使用默认值，避免应用启动失败
        }
        cache = Collections.unmodifiableMap(map);
    }

    @Override
    public List<SWBlogSiteConfig> findAll() {
        return mapper.findAll();
    }

    @Override
    public String get(String key, String defaultValue) {
        String v = cache.get(key);
        return v == null || v.isEmpty() ? defaultValue : v;
    }

    @Override
    public Map<String, String> siteMap() {
        return cache;
    }

    @Override
    public boolean save(String key, String value, String desc) {
        int rows = mapper.upsert(key, value == null ? "" : value, desc == null ? "" : desc);
        reload();
        return rows > 0;
    }

    @Override
    public boolean commentAuditEnabled() {
        return "1".equals(get("comment_audit", "0"));
    }

    @Override
    public String[] sensitiveWords() {
        String raw = get("sensitive_words", "");
        if (raw.trim().isEmpty()) {
            return new String[0];
        }
        String[] parts = raw.split("[,，]");
        String[] out = new String[parts.length];
        for (int i = 0; i < parts.length; i++) {
            out[i] = parts[i].trim();
        }
        return out;
    }
}
