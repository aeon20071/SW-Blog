/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.controller.rest;

import com.sw.blog.entity.SWBlogPost;
import com.sw.blog.entity.SWBlogPostCategory;
import com.sw.blog.entity.SWBlogPostListEntity;
import com.sw.blog.entity.SWBlogTag;
import com.sw.blog.service.SWBlogPostCategoryService;
import com.sw.blog.service.SWBlogPostService;
import com.sw.blog.service.SWBlogTagService;
import com.sw.blog.service.SWBlogUserService;
import com.sw.blog.util.BeanUtil;
import com.sw.blog.util.PageResult;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/** 标签归档（v3.2.0 P1 多维度归档）：/tag 全部标签、/tag/{tagName} 按标签筛文章。 */
@Controller
public class SWBlogTagController {

    @Resource
    private SWBlogTagService tagService;
    @Resource
    private SWBlogPostService postService;
    @Resource
    private SWBlogPostCategoryService categoryService;
    @Resource
    private SWBlogUserService userService;

    @GetMapping("/tag")
    public String tagCloud(Model model) {
        model.addAttribute("allTags", tagService.findAllWithCount());
        model.addAttribute("swBlogPostCategories", categoryService.getSWBlogPostCategories());
        model.addAttribute("hotTopicSWBlogPostList", postService.getHotTopicSWBlogPostList());
        model.addAttribute("allTitle", postService.getAllTitle());
        return "tag";
    }

    @GetMapping("/tag/{tagName}")
    public String tagPosts(@PathVariable("tagName") String tagName, Model model) {
        SWBlogTag tag = null;
        for (SWBlogTag t : tagService.findAll()) {
            if (tagName.equalsIgnoreCase(t.getTagName()) || tagName.equalsIgnoreCase(t.getTagSlug())) {
                tag = t;
                break;
            }
        }
        if (tag == null) {
            return "error/error_404";
        }
        List<Long> ids = tagService.findPostIdsByTagName(tag.getTagName());
        List<SWBlogPostListEntity> posts = new ArrayList<>();
        for (Long id : ids) {
            SWBlogPost p = postService.getSWBlogPostById(id);
            if (p != null) {
                SWBlogPostListEntity e = BeanUtil.copyList(java.util.Collections.singletonList(p), SWBlogPostListEntity.class).get(0);
                try {
                    e.setNickName(userService.getUserById(p.getPublishUserId()).getNickName());
                    e.setHeadImgUrl(userService.getUserById(p.getPublishUserId()).getHeadImgUrl());
                } catch (Exception ignored) {
                }
                posts.add(e);
            }
        }
        model.addAttribute("posts", posts);
        model.addAttribute("currentTag", tag.getTagName());
        model.addAttribute("pageResult", new PageResult(posts, posts.size(), Math.max(posts.size(), 1), 1));
        model.addAttribute("allTags", tagService.findAllWithCount());
        model.addAttribute("swBlogPostCategories", categoryService.getSWBlogPostCategories());
        model.addAttribute("hotTopicSWBlogPostList", postService.getHotTopicSWBlogPostList());
        model.addAttribute("allTitle", postService.getAllTitle());
        return "tag";
    }
}
