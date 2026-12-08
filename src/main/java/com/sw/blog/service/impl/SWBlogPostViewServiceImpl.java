/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service.impl;

import com.sw.blog.common.Constants;
import com.sw.blog.dao.SWBlogPostViewMapper;
import com.sw.blog.entity.SWBlogUser;
import com.sw.blog.service.SWBlogPostService;
import com.sw.blog.service.SWBlogPostViewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.UUID;

@Service
public class SWBlogPostViewServiceImpl implements SWBlogPostViewService {

    @Autowired
    private SWBlogPostViewMapper viewMapper;
    @Autowired
    private SWBlogPostService postService;

    private static final String VISITOR_COOKIE = "swBlogVisitor";

    @Override
    public boolean registerView(Long postId, HttpServletRequest request, HttpServletResponse response) {
        if (postId == null) {
            return false;
        }
        String visitor = visitorKey(request, response);
        if (viewMapper.countVisitorToday(postId, visitor) > 0) {
            return false;
        }
        Long userId = 0L;
        Object u = request.getSession(false) == null ? null
                : request.getSession(false).getAttribute(Constants.USER_SESSION_KEY);
        if (u instanceof SWBlogUser) {
            userId = ((SWBlogUser) u).getUserId();
        }
        String referer = request.getHeader("Referer");
        if (referer == null || referer.length() > 255) {
            referer = "";
        }
        viewMapper.insertView(postId, visitor, userId, referer);
        postService.increaseViews(postId);
        return true;
    }

    @Override
    public int countUniqueVisitors(Long postId) {
        return viewMapper.countUniqueVisitors(postId);
    }

    /** 读匿名访客 cookie；没有则生成并写入（一年有效，HttpOnly） */
    private String visitorKey(HttpServletRequest request, HttpServletResponse response) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie c : cookies) {
                if (VISITOR_COOKIE.equals(c.getName()) && c.getValue() != null && !c.getValue().isEmpty()) {
                    return c.getValue();
                }
            }
        }
        String key = UUID.randomUUID().toString().replace("-", "");
        Cookie cookie = new Cookie(VISITOR_COOKIE, key);
        cookie.setMaxAge(60 * 60 * 24 * 365);
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        response.addCookie(cookie);
        return key;
    }
}
