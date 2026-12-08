/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.dao;

import com.sw.blog.entity.SWBlogBadge;
import com.sw.blog.entity.SWBlogCommunityStats;
import com.sw.blog.entity.SWBlogUserBadge;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/** 勋章体系（v3.4.0）。 */
@Repository
public interface SWBlogBadgeMapper {

    List<SWBlogBadge> listAll();

    SWBlogBadge selectByCode(@Param("badgeCode") String badgeCode);

    int grant(@Param("userId") Long userId, @Param("badgeCode") String badgeCode);

    List<SWBlogUserBadge> listByUser(@Param("userId") Long userId);

    SWBlogCommunityStats selectCommunityStats(@Param("userId") Long userId);

    int addPoints(@Param("userId") Long userId, @Param("delta") int delta);
}
