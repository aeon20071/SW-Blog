/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.dao;

import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/** 站点数据分析聚合查询（v3.7.0 P1）。 */
@Repository
public interface SWBlogAnalyticsMapper {

    /** 汇总 PV/UV：key = totalPv,totalUv,todayPv,todayUv,weekPv,weekUv */
    Map<String, Object> summary();

    /** 近 days 天按天聚合：day/pv/uv */
    List<Map<String, Object>> trend(@Param("days") int days);

    /** 来源 TOP N：referer/cnt（排除空来源） */
    List<Map<String, Object>> sources(@Param("limit") int limit);

    /** 热门文章 TOP N：postId/postTitle/views */
    List<Map<String, Object>> hotPosts(@Param("limit") int limit);
}
