/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service.impl;

import com.sw.blog.dao.SWBlogPostRevisionMapper;
import com.sw.blog.entity.SWBlogPost;
import com.sw.blog.entity.SWBlogPostRevision;
import com.sw.blog.service.SWBlogPostRevisionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SWBlogPostRevisionServiceImpl implements SWBlogPostRevisionService {

    @Autowired
    private SWBlogPostRevisionMapper mapper;

    @Override
    public void archive(SWBlogPost oldPost, Long editorId) {
        if (oldPost == null || oldPost.getPostId() == null) {
            return;
        }
        SWBlogPostRevision r = new SWBlogPostRevision();
        r.setPostId(oldPost.getPostId());
        r.setVersionNo(oldPost.getPostVersion() == null ? 1 : oldPost.getPostVersion());
        r.setPostTitle(oldPost.getPostTitle());
        r.setPostContent(oldPost.getPostContent());
        r.setPostSummary(oldPost.getPostSummary());
        r.setEditedBy(editorId == null ? 0L : editorId);
        mapper.insertSelective(r);
    }

    @Override
    public List<SWBlogPostRevision> findByPostId(Long postId, Integer limit) {
        return mapper.findByPostId(postId, limit == null ? 20 : limit);
    }

    @Override
    public SWBlogPostRevision selectById(Long revisionId) {
        return mapper.selectById(revisionId);
    }
}
