/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.dao;

import com.sw.blog.entity.SWBlogSiteConfig;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SWBlogSiteConfigMapper {
    List<SWBlogSiteConfig> findAll();

    String selectValue(@Param("configKey") String configKey);

    int upsert(@Param("configKey") String configKey, @Param("configValue") String configValue,
               @Param("configDesc") String configDesc);
}
