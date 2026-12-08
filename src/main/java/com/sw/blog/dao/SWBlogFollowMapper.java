/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.dao;

import com.sw.blog.entity.SWBlogFollow;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/** 关注 / 粉丝（v3.4.0）。 */
@Repository
public interface SWBlogFollowMapper {

    int insert(SWBlogFollow record);

    int delete(@Param("followerId") Long followerId, @Param("followingId") Long followingId);

    int countByPair(@Param("followerId") Long followerId, @Param("followingId") Long followingId);

    long countFollowing(@Param("userId") Long userId);

    long countFollowers(@Param("userId") Long userId);

    List<SWBlogFollow> listFollowing(@Param("userId") Long userId, @Param("limit") int limit);

    List<SWBlogFollow> listFollowers(@Param("userId") Long userId, @Param("limit") int limit);
}
