/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service;

import com.sw.blog.entity.SWBlogSiteConfig;

import java.util.List;
import java.util.Map;

/** 站点配置（v3.2.0 P1）。 */
public interface SWBlogSiteConfigService {
    List<SWBlogSiteConfig> findAll();

    String get(String key, String defaultValue);

    /** 站点全局配置快照（含默认值），供模板与 SEO 使用 */
    Map<String, String> siteMap();

    boolean save(String key, String value, String desc);

    /** 评论是否先审后发 */
    boolean commentAuditEnabled();

    /** 敏感词数组 */
    String[] sensitiveWords();

    /** 刷新内存缓存 */
    void reload();
}
