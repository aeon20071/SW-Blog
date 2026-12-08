/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.controller.rest;

import com.sw.blog.common.Constants;
import com.sw.blog.entity.SWBlogCommunityStats;
import com.sw.blog.entity.SWBlogFollow;
import com.sw.blog.entity.SWBlogUser;
import com.sw.blog.entity.SWBlogUserBadge;
import com.sw.blog.entity.SWBlogNotification;
import com.sw.blog.service.SWBlogFollowService;
import com.sw.blog.service.SWBlogNotificationService;
import com.sw.blog.service.SWBlogPointsService;
import com.sw.blog.service.SWBlogUserService;
import com.sw.blog.util.Result;
import com.sw.blog.util.ResultGenerator;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 社区能力（v3.4.0）：关注 / 粉丝、积分等级与勋章。 */
@Controller
public class SWBlogCommunityController {

    @Resource
    private SWBlogFollowService followService;

    @Resource
    private SWBlogPointsService pointsService;

    @Resource
    private SWBlogUserService swBlogUserService;

    @Resource
    private SWBlogNotificationService notificationService;

    private SWBlogUser currentUser(HttpSession session) {
        return (SWBlogUser) session.getAttribute(Constants.USER_SESSION_KEY);
    }

    /** 关注 / 取消关注切换。 */
    @PostMapping("/follow/toggle/{userId}")
    @ResponseBody
    public Result toggleFollow(@PathVariable("userId") Long userId, HttpSession session) {
        SWBlogUser user = currentUser(session);
        if (user == null) {
            return ResultGenerator.genFailResult("请先登录");
        }
        if (userId == null || userId <= 0 || userId.equals(user.getUserId())) {
            return ResultGenerator.genFailResult("不能关注自己");
        }
        SWBlogUser target = swBlogUserService.getUserById(userId);
        if (target == null || target.getDeleted() != null && target.getDeleted() == 1) {
            return ResultGenerator.genFailResult("该用户不存在");
        }
        boolean following = followService.toggle(user.getUserId(), userId);
        if (following) {
            pointsService.addPoints(user.getUserId(), SWBlogPointsService.POINTS_FOLLOW);
            // 被关注者收到站内通知（自己关注自己已在前面拦截）
            SWBlogNotification notification = new SWBlogNotification();
            notification.setReceiverId(userId);
            notification.setSenderId(user.getUserId());
            notification.setType(SWBlogNotificationService.TYPE_FOLLOW);
            notification.setContent((user.getNickName() == null ? "一位会员" : user.getNickName()) + " 关注了你");
            notificationService.notify(notification);
            pointsService.checkAndGrantBadges(userId);
        }
        Map<String, Object> data = new HashMap<>();
        data.put("following", following);
        data.put("followers", followService.countFollowers(userId));
        return ResultGenerator.genSuccessResult(data);
    }

    /** 用户社区概况：关注数、粉丝数、是否关注、积分等级、勋章。 */
    @GetMapping("/community/profile/{userId}")
    @ResponseBody
    public Result profile(@PathVariable("userId") Long userId, HttpSession session) {
        if (userId == null || userId <= 0) {
            return ResultGenerator.genFailResult("参数错误");
        }
        SWBlogUser viewer = currentUser(session);
        Map<String, Object> data = new HashMap<>();
        data.put("followingCount", followService.countFollowing(userId));
        data.put("followerCount", followService.countFollowers(userId));
        data.put("following", viewer != null && followService.isFollowing(viewer.getUserId(), userId));

        SWBlogUser target = swBlogUserService.getUserById(userId);
        if (target == null) {
            return ResultGenerator.genFailResult("用户不存在");
        }
        data.put("points", target.getUserPoints() == null ? 0 : target.getUserPoints());
        data.put("level", target.getLevel());
        data.put("levelLabel", target.getLevelLabel());
        data.put("pointsToNext", target.getPointsToNextLevel());

        List<Map<String, Object>> badges = new ArrayList<>();
        for (SWBlogUserBadge b : pointsService.listBadges(userId)) {
            Map<String, Object> item = new HashMap<>();
            item.put("name", b.getBadgeName());
            item.put("icon", b.getBadgeIcon());
            item.put("color", b.getBadgeColor());
            item.put("desc", b.getBadgeDesc());
            badges.add(item);
        }
        data.put("badges", badges);
        return ResultGenerator.genSuccessResult(data);
    }

    /** 关注列表 / 粉丝列表：type=following|followers。 */
    @GetMapping("/community/list/{userId}/{type}")
    @ResponseBody
    public Result list(@PathVariable("userId") Long userId,
                       @PathVariable("type") String type,
                       HttpSession session) {
        List<SWBlogFollow> records;
        boolean followingType = "following".equalsIgnoreCase(type);
        if (!followingType && !"followers".equalsIgnoreCase(type)) {
            return ResultGenerator.genFailResult("参数错误");
        }
        records = followingType
                ? followService.listFollowing(userId, 100)
                : followService.listFollowers(userId, 100);
        List<Long> userIds = new ArrayList<>();
        for (SWBlogFollow f : records) {
            userIds.add(followingType ? f.getFollowingId() : f.getFollowerId());
        }
        List<Map<String, Object>> users = new ArrayList<>();
        if (!userIds.isEmpty()) {
            for (SWBlogUser u : swBlogUserService.getUsersByIds(userIds)) {
                Map<String, Object> item = new HashMap<>();
                item.put("userId", u.getUserId());
                item.put("nickName", u.getNickName());
                item.put("headImgUrl", u.getHeadImgUrl());
                users.add(item);
            }
        }
        return ResultGenerator.genSuccessResult(users);
    }

    /** 我的积分与勋章（个人中心用）。 */
    @GetMapping("/community/me")
    @ResponseBody
    public Result me(HttpSession session) {
        SWBlogUser user = currentUser(session);
        if (user == null) {
            return ResultGenerator.genFailResult("请先登录");
        }
        SWBlogCommunityStats stats = pointsService.getStats(user.getUserId());
        Map<String, Object> data = new HashMap<>();
        data.put("points", user.getUserPoints() == null ? 0 : user.getUserPoints());
        data.put("level", user.getLevel());
        data.put("levelLabel", user.getLevelLabel());
        data.put("pointsToNext", user.getPointsToNextLevel());
        if (stats != null) {
            data.put("postCount", stats.getPostCount());
            data.put("commentCount", stats.getCommentCount());
        }
        List<Map<String, Object>> badges = new ArrayList<>();
        for (SWBlogUserBadge b : pointsService.listBadges(user.getUserId())) {
            Map<String, Object> item = new HashMap<>();
            item.put("name", b.getBadgeName());
            item.put("icon", b.getBadgeIcon());
            item.put("color", b.getBadgeColor());
            item.put("desc", b.getBadgeDesc());
            badges.add(item);
        }
        data.put("badges", badges);
        return ResultGenerator.genSuccessResult(data);
    }
}
