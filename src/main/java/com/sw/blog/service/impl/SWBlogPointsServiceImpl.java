/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service.impl;

import com.sw.blog.dao.SWBlogBadgeMapper;
import com.sw.blog.entity.SWBlogCommunityStats;
import com.sw.blog.entity.SWBlogUserBadge;
import com.sw.blog.service.SWBlogPointsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class SWBlogPointsServiceImpl implements SWBlogPointsService {

    @Autowired
    private SWBlogBadgeMapper badgeMapper;

    @Override
    public void addPoints(Long userId, int delta) {
        if (userId == null || userId <= 0 || delta == 0 || badgeMapper == null) {
            return;
        }
        badgeMapper.addPoints(userId, delta);
        checkAndGrantBadges(userId);
    }

    @Override
    public SWBlogCommunityStats getStats(Long userId) {
        return userId == null ? null : badgeMapper.selectCommunityStats(userId);
    }

    @Override
    public List<SWBlogUserBadge> listBadges(Long userId) {
        if (userId == null || userId <= 0) {
            return Collections.emptyList();
        }
        return badgeMapper.listByUser(userId);
    }

    @Override
    public int checkAndGrantBadges(Long userId) {
        if (userId == null || userId <= 0) {
            return 0;
        }
        SWBlogCommunityStats stats = badgeMapper.selectCommunityStats(userId);
        if (stats == null) {
            return 0;
        }
        int granted = 0;
        int posts = stats.getPostCount() == null ? 0 : stats.getPostCount();
        int comments = stats.getCommentCount() == null ? 0 : stats.getCommentCount();
        long followers = stats.getFollowerCount() == null ? 0 : stats.getFollowerCount();
        int points = stats.getPoints() == null ? 0 : stats.getPoints();

        if (posts >= 1) granted += grant(userId, "first_post");
        if (posts >= 10) granted += grant(userId, "post_10");
        if (comments >= 10) granted += grant(userId, "comment_10");
        if (points >= 100) granted += grant(userId, "points_100");
        if (points >= 500) granted += grant(userId, "points_500");
        if (followers >= 10) granted += grant(userId, "followers_10");
        // 元老勋章：注册满 180 天
        if (stats.getCreateTime() != null
                && System.currentTimeMillis() - stats.getCreateTime().getTime() >= 180L * 24 * 60 * 60 * 1000) {
            granted += grant(userId, "old_timer");
        }
        return granted;
    }

    private int grant(Long userId, String badgeCode) {
        return badgeMapper.grant(userId, badgeCode);
    }
}
