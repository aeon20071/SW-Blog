/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service;

import com.sw.blog.entity.SWBlogSearchResult;
import com.sw.blog.util.PageResult;

import java.util.List;

/** v3.6.0 P0 独立搜索服务 */
public interface SWBlogSearchService {

    /** 解析后的关键词（可能为空） */
    List<String> parseTerms(String keyword);

    /** 搜索已发布文章；terms 为空时返回空结果 */
    PageResult search(List<String> terms, Long categoryId, String sort, int page);

    /** 填充结果的作者昵称与头像 */
    void fillAuthors(List<SWBlogSearchResult> results);
}
