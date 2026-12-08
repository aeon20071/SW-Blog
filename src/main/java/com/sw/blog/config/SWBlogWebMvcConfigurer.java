/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.config;

import com.sw.blog.common.Constants;
import com.sw.blog.interceptor.SWBlogAdminInterceptor;
import com.sw.blog.interceptor.SWBlogAutoLoginInterceptor;
import com.sw.blog.interceptor.SWBlogCsrfInterceptor;
import com.sw.blog.interceptor.SWBlogLoginInterceptor;
import com.sw.blog.interceptor.SWBlogUploadSecurityInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class SWBlogWebMvcConfigurer implements WebMvcConfigurer {

    @Autowired
    private SWBlogLoginInterceptor swBlogLoginInterceptor;

    @Autowired
    private SWBlogAutoLoginInterceptor swBlogAutoLoginInterceptor;

    @Autowired
    private SWBlogAdminInterceptor swBlogAdminInterceptor;

    @Autowired
    private SWBlogCsrfInterceptor swBlogCsrfInterceptor;

    @Autowired
    private SWBlogUploadSecurityInterceptor swBlogUploadSecurityInterceptor;

    @Autowired
    private org.springframework.web.servlet.i18n.LocaleChangeInterceptor localeChangeInterceptor;

    public void addInterceptors(InterceptorRegistry registry) {
        // v3.8.0：语言切换（?lang=），放在最前，后续重定向与模板均使用新 Locale
        registry.addInterceptor(localeChangeInterceptor);
        // v3.6.0 P0：上传目录禁止嗅探与脚本执行
        registry.addInterceptor(swBlogUploadSecurityInterceptor).addPathPatterns("/upload/**");
        // v2.9.0：先跑自动登录（读取「记住我」cookie 恢复 session），后台/前台校验都依赖它。
        // 静态资源不需要登录态，直接跳过以免每个 css/js 都查一次库。
        registry.addInterceptor(swBlogAutoLoginInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/css/**", "/js/**", "/images/**", "/fonts/**",
                        "/layui/**", "/admin/css/**", "/admin/js/**", "/admin/fonts/**", "/upload/**",
                        // v3.8.0：运维/文档端点不应触发自动登录查库
                        "/actuator/**", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html", "/webjars/**");
        // v3.1.0 CSRF：后台 GET 签发令牌，所有写操作必须回传令牌
        registry.addInterceptor(swBlogCsrfInterceptor)
                .addPathPatterns("/admin/**")
                .excludePathPatterns("/admin/css/**", "/admin/js/**", "/admin/fonts/**", "/admin/images/**");
        // 后台权限保护：统一账号 + v3.0.0 分级，编辑及以上可进入，敏感路由按权限点校验（入口路由自身放行，由控制器分流）
        registry.addInterceptor(swBlogAdminInterceptor)
                .addPathPatterns("/admin/**")
                .excludePathPatterns("/admin/toAdmin", "/admin/tologin",
                        "/admin/", "/admin", "/admin/admin",
                        "/admin/css/**", "/admin/js/**", "/admin/fonts/**", "/admin/images/**");
        // 登陆拦截
        registry.addInterceptor(swBlogLoginInterceptor)
                .excludePathPatterns("/register")
                .excludePathPatterns("/login")
                .addPathPatterns("/logout")
                .addPathPatterns("/addPostPage")
                .addPathPatterns("/addPost")
                .addPathPatterns("/addCollect/**")
                .addPathPatterns("/delCollect/**")
                .addPathPatterns("/editPostPage/**")
                .addPathPatterns("/editPost")
                .addPathPatterns("/detail/**")
                .addPathPatterns("/uploadFile")
                .addPathPatterns("/uploadFiles")
                .addPathPatterns("/updateUserInfo")
                .addPathPatterns("/updateHeadImg")
                .addPathPatterns("/updatePassword")
                .addPathPatterns("/userCenter")
                .addPathPatterns("/userCenter/**")
                .addPathPatterns("/myCenter")
                .addPathPatterns("/userSet")
                .addPathPatterns("/notification/**")
                .addPathPatterns("/follow/**")
                .addPathPatterns("/community/me")
                .addPathPatterns("/updateEmailNotify");
    }

    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/upload/**").addResourceLocations("file:" + Constants.FILE_UPLOAD_DIC);
    }
}
