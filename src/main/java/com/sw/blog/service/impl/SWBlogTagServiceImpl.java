/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service.impl;

import com.sw.blog.dao.SWBlogTagMapper;
import com.sw.blog.entity.SWBlogTag;
import com.sw.blog.service.SWBlogTagService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class SWBlogTagServiceImpl implements SWBlogTagService {

    @Autowired
    private SWBlogTagMapper mapper;

    @Override
    @Cacheable(cacheNames = "blogTags", key = "'withCount'")
    public List<SWBlogTag> findAllWithCount() {
        return mapper.findAllWithCount();
    }

    @Override
    @Cacheable(cacheNames = "blogTags", key = "'all'")
    public List<SWBlogTag> findAll() {
        return mapper.findAll();
    }

    @Override
    @Transactional
    @CacheEvict(cacheNames = "blogTags", allEntries = true)
    public void syncPostTags(Long postId, String tagsLiteral) {
        if (postId == null) {
            return;
        }
        mapper.deletePostTags(postId);
        if (!StringUtils.hasLength(tagsLiteral)) {
            return;
        }
        Set<String> names = new LinkedHashSet<>();
        for (String part : tagsLiteral.split("[,，、]")) {
            String name = part.trim();
            if (name.length() > 16) {
                name = name.substring(0, 16);
            }
            if (!name.isEmpty()) {
                names.add(name);
            }
        }
        for (String name : names) {
            SWBlogTag tag = mapper.selectByTagName(name);
            if (tag == null) {
                SWBlogTag t = new SWBlogTag();
                t.setTagName(name);
                t.setTagSlug("tag-" + name.hashCode());
                mapper.insertSelective(t);
                tag = mapper.selectByTagName(name);
            }
            if (tag != null && tag.getTagId() != null) {
                mapper.insertPostTag(postId, tag.getTagId());
            }
        }
    }

    @Override
    public String tagsOfPost(Long postId) {
        List<String> names = mapper.findTagNamesByPostId(postId);
        return String.join(",", names == null ? new ArrayList<>() : names);
    }

    @Override
    public List<Long> findPostIdsByTagName(String tagName) {
        return mapper.findPostIdsByTagName(tagName);
    }
}
