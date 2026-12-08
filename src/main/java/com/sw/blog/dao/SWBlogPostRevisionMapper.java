/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.dao;

import com.sw.blog.entity.SWBlogPostRevision;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SWBlogPostRevisionMapper {
    int insertSelective(SWBlogPostRevision record);

    List<SWBlogPostRevision> findByPostId(@Param("postId") Long postId, @Param("limit") Integer limit);

    SWBlogPostRevision selectById(@Param("revisionId") Long revisionId);
}
