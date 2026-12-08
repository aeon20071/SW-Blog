/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service;

import com.sw.blog.entity.SWBlogTag;

import java.util.List;

/** 标签服务（v3.2.0 P1 多维度归档）。 */
public interface SWBlogTagService {
    List<SWBlogTag> findAllWithCount();

    List<SWBlogTag> findAll();

    /** 按逗号分隔的标签名同步某帖的标签关联；不存在则自动建标签 */
    void syncPostTags(Long postId, String tagsLiteral);

    /** 取某帖的标签名（逗号分隔） */
    String tagsOfPost(Long postId);

    /** 按标签名取已发布帖子id */
    List<Long> findPostIdsByTagName(String tagName);
}
