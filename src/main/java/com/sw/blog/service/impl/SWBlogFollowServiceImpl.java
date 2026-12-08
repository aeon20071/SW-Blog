/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service.impl;

import com.sw.blog.dao.SWBlogFollowMapper;
import com.sw.blog.entity.SWBlogFollow;
import com.sw.blog.service.SWBlogFollowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class SWBlogFollowServiceImpl implements SWBlogFollowService {

    @Autowired
    private SWBlogFollowMapper followMapper;

    @Override
    public boolean toggle(Long followerId, Long followingId) {
        if (followerId == null || followingId == null || followerId <= 0 || followingId <= 0
                || followerId.equals(followingId)) {
            return false;
        }
        if (followMapper.countByPair(followerId, followingId) > 0) {
            followMapper.delete(followerId, followingId);
            return false;
        }
        SWBlogFollow record = new SWBlogFollow();
        record.setFollowerId(followerId);
        record.setFollowingId(followingId);
        followMapper.insert(record);
        return true;
    }

    @Override
    public boolean isFollowing(Long followerId, Long followingId) {
        if (followerId == null || followingId == null) {
            return false;
        }
        return followMapper.countByPair(followerId, followingId) > 0;
    }

    @Override
    public long countFollowing(Long userId) {
        return userId == null ? 0 : followMapper.countFollowing(userId);
    }

    @Override
    public long countFollowers(Long userId) {
        return userId == null ? 0 : followMapper.countFollowers(userId);
    }

    @Override
    public List<SWBlogFollow> listFollowing(Long userId, int limit) {
        if (userId == null) {
            return Collections.emptyList();
        }
        return followMapper.listFollowing(userId, limit <= 0 || limit > 100 ? 20 : limit);
    }

    @Override
    public List<SWBlogFollow> listFollowers(Long userId, int limit) {
        if (userId == null) {
            return Collections.emptyList();
        }
        return followMapper.listFollowers(userId, limit <= 0 || limit > 100 ? 20 : limit);
    }
}
