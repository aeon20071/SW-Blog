/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

/** v3.8.0 工程化：启用 Spring Cache（具体实现由 spring.cache.type=caffeine 决定）。 */
@Configuration
@EnableCaching
public class SWBlogCacheConfig {
}
