/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.dao;

import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SWBlogPostViewMapper {
    /** 同一访客当天是否已浏览该帖（去重核心） */
    int countVisitorToday(@Param("postId") Long postId, @Param("visitorKey") String visitorKey);

    int insertView(@Param("postId") Long postId, @Param("visitorKey") String visitorKey,
                   @Param("userId") Long userId, @Param("referer") String referer);

    /** 独立访客数 */
    int countUniqueVisitors(@Param("postId") Long postId);

    /** 全站独立访客数 */
    int countAllUniqueVisitors();
}
