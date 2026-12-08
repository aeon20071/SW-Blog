/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service;

import com.sw.blog.entity.SWBlogFollow;

import java.util.List;

/** 关注 / 粉丝（v3.4.0）。 */
public interface SWBlogFollowService {

    /** 切换关注：当前未关注则关注并返回 true，已关注则取消并返回 false；不能关注自己。 */
    boolean toggle(Long followerId, Long followingId);

    boolean isFollowing(Long followerId, Long followingId);

    long countFollowing(Long userId);

    long countFollowers(Long userId);

    List<SWBlogFollow> listFollowing(Long userId, int limit);

    List<SWBlogFollow> listFollowers(Long userId, int limit);
}
