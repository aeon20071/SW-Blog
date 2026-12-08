/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.dao;

import com.sw.blog.entity.SWBlogTag;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SWBlogTagMapper {
    List<SWBlogTag> findAll();

    /** 带文章数的标签列表 */
    List<SWBlogTag> findAllWithCount();

    SWBlogTag selectByTagName(@Param("tagName") String tagName);

    SWBlogTag selectById(@Param("tagId") Long tagId);

    int insertSelective(SWBlogTag record);

    /** 查某帖的标签名列表 */
    List<String> findTagNamesByPostId(@Param("postId") Long postId);

    /** 按标签名查已发布帖子id */
    List<Long> findPostIdsByTagName(@Param("tagName") String tagName);

    /** 替换某帖的标签：先删后插 */
    int deletePostTags(@Param("postId") Long postId);

    int insertPostTag(@Param("postId") Long postId, @Param("tagId") Long tagId);
}
