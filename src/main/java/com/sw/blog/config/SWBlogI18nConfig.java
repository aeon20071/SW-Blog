/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;

import javax.annotation.PostConstruct;
import java.util.Locale;
import java.util.TimeZone;

/**
 * v3.8.0 工程化：i18n 与时区。
 * 语言通过 ?lang=zh_CN / ?lang=en_US 切换并写入 Cookie（30 天）；
 * 时区统一由 blog.timezone 配置，保证模板日期、Jackson 序列化与 JVM 默认时区一致。
 */
@Configuration
public class SWBlogI18nConfig {

    @Value("${blog.timezone:Asia/Shanghai}")
    private String timezone;

    @Bean
    public CookieLocaleResolver localeResolver() {
        CookieLocaleResolver resolver = new CookieLocaleResolver();
        resolver.setDefaultLocale(Locale.SIMPLIFIED_CHINESE);
        resolver.setCookieName("SWBLOG_LANG");
        resolver.setCookieMaxAge(30 * 24 * 3600);
        return resolver;
    }

    @Bean
    public LocaleChangeInterceptor localeChangeInterceptor() {
        LocaleChangeInterceptor interceptor = new LocaleChangeInterceptor();
        interceptor.setParamName("lang");
        return interceptor;
    }

    @PostConstruct
    public void applyTimezone() {
        TimeZone.setDefault(TimeZone.getTimeZone(timezone));
    }
}
