/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.advice;

import com.sw.blog.service.SWBlogSiteConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.ControllerAdvice;

import java.util.Map;

/** 把站点配置注入所有视图（v3.2.0 P1），模板用 ${site.xxx} 读取。 */
@ControllerAdvice
public class SWBlogSiteModelAdvice {

    @Autowired
    private SWBlogSiteConfigService siteConfigService;

    @Value("${blog.timezone:Asia/Shanghai}")
    private String timezone;

    @ModelAttribute("site")
    public Map<String, String> site() {
        return siteConfigService.siteMap();
    }

    /** v3.8.0：模板可用 ${blogTimezone} / ${blogLocale} 做时区与语言相关展示。 */
    @ModelAttribute("blogTimezone")
    public String blogTimezone() {
        return timezone;
    }

    @ModelAttribute("blogLocale")
    public String blogLocale() {
        return LocaleContextHolder.getLocale().toLanguageTag();
    }
}
