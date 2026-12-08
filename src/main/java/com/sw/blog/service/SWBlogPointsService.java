/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service;

import com.sw.blog.entity.SWBlogCommunityStats;
import com.sw.blog.entity.SWBlogUserBadge;

import java.util.List;

/** 社区积分与勋章（v3.4.0）。 */
public interface SWBlogPointsService {

    /** 积分变更原因常量 */
    int POINTS_REGISTER = 10;
    int POINTS_LOGIN = 1;
    int POINTS_POST = 20;
    int POINTS_COMMENT = 5;
    int POINTS_LIKED = 2;
    int POINTS_FOLLOW = 1;

    /** 加分（delta 可为负），并自动检查勋章授予。 */
    void addPoints(Long userId, int delta);

    SWBlogCommunityStats getStats(Long userId);

    List<SWBlogUserBadge> listBadges(Long userId);

    /** 按当前统计补齐应得的勋章，返回新授予数量。 */
    int checkAndGrantBadges(Long userId);
}
