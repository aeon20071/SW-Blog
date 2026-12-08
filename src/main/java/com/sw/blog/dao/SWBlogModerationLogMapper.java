/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.dao;

import com.sw.blog.entity.SWBlogModerationLog;
import com.sw.blog.entity.SWBlogModerationTarget;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 自动审核日志（v3.5.0）。 */
public interface SWBlogModerationLogMapper {

    int insert(SWBlogModerationLog log);

    List<SWBlogModerationLog> findRecent(@Param("limit") int limit);

    Long countToday(@Param("decision") int decision);

    Long countPending(@Param("targetType") String targetType);

    Long countRejectedByAuthor(@Param("authorId") Long authorId);

    List<SWBlogModerationTarget> findPending(@Param("limit") int limit);
}
