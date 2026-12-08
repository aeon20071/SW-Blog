/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service;

import com.sw.blog.entity.SWBlogPost;
import com.sw.blog.entity.SWBlogPostRevision;

import java.util.List;

/** 文章版本历史（v3.2.0 P1）。 */
public interface SWBlogPostRevisionService {
    /** 编辑前存档旧版本 */
    void archive(SWBlogPost oldPost, Long editorId);

    List<SWBlogPostRevision> findByPostId(Long postId, Integer limit);

    SWBlogPostRevision selectById(Long revisionId);
}
