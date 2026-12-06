/**
 * 严肃声明：
 * 开源版本请务必保留此注释头信息，若删除我方将保留所有法律责任追究！
 * 可正常分享和学习源码，不得用于违法犯罪活动，违者必究！
 * Copyright (c) 2021 十三 all rights reserved.
 * 版权所有，侵权必究！
 */
package com.my.bbs.config;

import com.my.bbs.common.Constants;
import com.my.bbs.interceptor.SWBlogAdminInterceptor;
import com.my.bbs.interceptor.SWBlogAutoLoginInterceptor;
import com.my.bbs.interceptor.SWBlogLoginInterceptor;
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

    public void addInterceptors(InterceptorRegistry registry) {
        // 后台登录保护（登录页与登录请求本身放行）
        registry.addInterceptor(swBlogAdminInterceptor)
                .addPathPatterns("/admin/**")
                .excludePathPatterns("/admin/login", "/admin/toAdmin", "/admin/tologin",
                        "/admin/", "/admin", "/admin/admin",
                        "/admin/css/**", "/admin/js/**", "/admin/fonts/**", "/admin/images/**");
        // v1.8.0：先跑自动登录（读取「记住我」cookie 恢复 session），再做登录校验。
        // 静态资源不需要登录态，直接跳过以免每个 css/js 都查一次库。
        registry.addInterceptor(swBlogAutoLoginInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/css/**", "/js/**", "/images/**", "/fonts/**",
                        "/layui/**", "/admin/css/**", "/admin/js/**", "/admin/fonts/**", "/upload/**");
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
                .addPathPatterns("/userSet");
    }

    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/upload/**").addResourceLocations("file:" + Constants.FILE_UPLOAD_DIC);
    }
}
