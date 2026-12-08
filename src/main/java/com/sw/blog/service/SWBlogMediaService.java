/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service;

import com.sw.blog.entity.SWBlogMedia;
import com.sw.blog.util.PageResult;

import java.util.Map;

/** 媒体库（v3.7.0 P1）。 */
public interface SWBlogMediaService {

    /** 上传落盘后登记到媒体库；同一磁盘文件名不重复登记 */
    void register(String fileName, String originalName, String url, String mimeType, long size, Long uploaderId);

    PageResult list(int page);

    SWBlogMedia getById(Long mediaId);

    /** 删除登记并删除物理文件，返回是否成功 */
    boolean delete(Long mediaId);

    Map<String, Object> storage();
}
