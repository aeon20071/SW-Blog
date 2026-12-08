/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.dao;

import com.sw.blog.entity.SWBlogMedia;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/** 媒体库数据访问（v3.7.0 P1）。 */
@Repository
public interface SWBlogMediaMapper {

    int insert(SWBlogMedia media);

    /** 分页列表，带上传者昵称 */
    List<SWBlogMedia> findPage(@Param("start") int start, @Param("limit") int limit);

    int countAll();

    SWBlogMedia selectByFileName(@Param("fileName") String fileName);

    SWBlogMedia selectById(@Param("mediaId") Long mediaId);

    int deleteById(@Param("mediaId") Long mediaId);

    /** 容量统计：count / totalSize */
    Map<String, Object> storage();
}
