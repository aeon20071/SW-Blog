/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service.impl;

import com.sw.blog.dao.SWBlogPostMapper;
import com.sw.blog.dao.SWBlogUserMapper;
import com.sw.blog.entity.SWBlogPost;
import com.sw.blog.entity.SWBlogSearchResult;
import com.sw.blog.entity.SWBlogUser;
import com.sw.blog.service.SWBlogSearchService;
import com.sw.blog.util.PageQueryUtil;
import com.sw.blog.util.PageResult;
import com.sw.blog.util.SearchHighlighter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SWBlogSearchServiceImpl implements SWBlogSearchService {

    private static final int PAGE_SIZE = 10;
    /** 深分页限制：搜索引擎场景下超过 20 页没有实际意义，也避免 offset 过大拖慢数据库 */
    private static final int MAX_PAGE = 20;

    @Autowired
    private SWBlogPostMapper postMapper;

    @Autowired
    private SWBlogUserMapper userMapper;

    /** 站长可在 application.properties 打开正文搜索；默认关闭以保证性能 */
    @Value("${blog.search.include-content:false}")
    private boolean includeContent;

    @Override
    public List<String> parseTerms(String keyword) {
        return SearchHighlighter.parseTerms(keyword);
    }

    @Override
    public PageResult search(List<String> terms, Long categoryId, String sort, int page) {
        int safePage = Math.max(1, Math.min(page, MAX_PAGE));
        if (CollectionUtils.isEmpty(terms)) {
            return new PageResult(Collections.emptyList(), 0, PAGE_SIZE, safePage);
        }
        Map<String, Object> params = new HashMap<>();
        params.put("terms", terms);
        params.put("categoryId", categoryId);
        params.put("sort", sort);
        params.put("includeContent", includeContent);
        params.put("page", safePage);
        params.put("limit", PAGE_SIZE);
        PageQueryUtil query = new PageQueryUtil(params);

        int total = postMapper.countSearchPosts(query);
        List<SWBlogPost> posts = postMapper.searchPosts(query);
        List<SWBlogSearchResult> results = new ArrayList<>();
        if (!CollectionUtils.isEmpty(posts)) {
            for (SWBlogPost post : posts) {
                SWBlogSearchResult item = new SWBlogSearchResult();
                item.setPostId(post.getPostId());
                item.setPublishUserId(post.getPublishUserId());
                item.setPostTitle(SearchHighlighter.highlight(post.getPostTitle(), terms));
                item.setPostSummary(SearchHighlighter.highlight(post.getPostSummary(), terms));
                item.setPostCategoryName(post.getPostCategoryName());
                item.setPostViews(post.getPostViews());
                item.setPostComments(post.getPostComments());
                item.setCreateTime(post.getCreateTime());
                results.add(item);
            }
            fillAuthors(results);
        }
        return new PageResult(results, total, PAGE_SIZE, safePage);
    }

    @Override
    public void fillAuthors(List<SWBlogSearchResult> results) {
        List<Long> userIds = results.stream()
                .map(SWBlogSearchResult::getPublishUserId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        if (userIds.isEmpty()) {
            return;
        }
        List<SWBlogUser> users = userMapper.selectByPrimaryKeys(userIds);
        if (CollectionUtils.isEmpty(users)) {
            return;
        }
        Map<Long, SWBlogUser> userMap = users.stream()
                .collect(Collectors.toMap(SWBlogUser::getUserId, Function.identity(), (a, b) -> a));
        for (SWBlogSearchResult item : results) {
            SWBlogUser user = userMap.get(item.getPublishUserId());
            if (user != null) {
                item.setNickName(user.getNickName());
                item.setHeadImgUrl(user.getHeadImgUrl());
            }
        }
    }
}
